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
@Order(1)
@RequiredArgsConstructor
@Slf4j
public class AwesomeApiProvider implements ExchangeRateProvider {

    private final WebClient webClient;
    private final ExchangeRateProperties properties;

    @Override
    public String getProviderName() {
        return "AwesomeAPI";
    }

    @Override
    public BigDecimal getUsdToBrlRate() {
        try {
            Map<String, Map<String, String>> response = webClient.get()
                    .uri(properties.getAwesomeApiUrl())
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Map<String, String>>>() {})
                    .block();

            if (response == null || !response.containsKey("USDBRL")) {
                throw new CotacaoIndisponivelException("AwesomeAPI indisponível");
            }

            String bid = response.get("USDBRL").get("bid");
            log.info("Cotação obtida da AwesomeAPI: USD/BRL = {}", bid);
            return new BigDecimal(bid);
        } catch (WebClientException e) {
            log.warn("Erro ao consultar AwesomeAPI: {}", e.getMessage());
            throw new CotacaoIndisponivelException("AwesomeAPI indisponível");
        } catch (Exception e) {
            log.warn("Erro inesperado ao consultar AwesomeAPI: {}", e.getMessage());
            throw new CotacaoIndisponivelException("AwesomeAPI indisponível");
        }
    }
}
