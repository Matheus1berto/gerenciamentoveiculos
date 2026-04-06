package br.com.tinnova.veiculosapi.service.exchange;

import br.com.tinnova.veiculosapi.config.ExchangeRateProperties;
import br.com.tinnova.veiculosapi.exception.CotacaoIndisponivelException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientException;

import java.math.BigDecimal;
import java.util.Map;

@Service
@Order(2)
@RequiredArgsConstructor
@Slf4j
public class FrankfurterProvider implements ExchangeRateProvider {

    private final WebClient webClient;
    private final ExchangeRateProperties properties;

    @Override
    public String getProviderName() {
        return "Frankfurter";
    }

    @Override
    public BigDecimal getUsdToBrlRate() {
        try {
            Map<String, Object> response = webClient.get()
                    .uri(properties.getFrankfurterUrl())
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                    .block();

            if (response == null || !response.containsKey("rates")) {
                throw new CotacaoIndisponivelException("Frankfurter indisponível");
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> rates = (Map<String, Object>) response.get("rates");
            Object brlRate = rates.get("BRL");

            if (brlRate == null) {
                throw new CotacaoIndisponivelException("Frankfurter indisponível");
            }

            BigDecimal rate = new BigDecimal(brlRate.toString());
            log.info("Cotação obtida da Frankfurter: USD/BRL = {}", rate);
            return rate;
        } catch (WebClientException e) {
            log.warn("Erro ao consultar Frankfurter: {}", e.getMessage());
            throw new CotacaoIndisponivelException("Frankfurter indisponível");
        } catch (CotacaoIndisponivelException e) {
            throw e;
        } catch (Exception e) {
            log.warn("Erro inesperado ao consultar Frankfurter: {}", e.getMessage());
            throw new CotacaoIndisponivelException("Frankfurter indisponível");
        }
    }
}
