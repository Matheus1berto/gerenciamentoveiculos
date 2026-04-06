package br.com.tinnova.veiculosapi.service.exchange;

import br.com.tinnova.veiculosapi.config.ExchangeRateProperties;
import br.com.tinnova.veiculosapi.exception.CotacaoIndisponivelException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FrankfurterProviderTest {

    @Mock
    private WebClient webClient;
    @Mock
    private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;
    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;
    @Mock
    private WebClient.ResponseSpec responseSpec;
    @Mock
    private ExchangeRateProperties properties;

    @Test
    @DisplayName("deve retornar cotação quando Frankfurter responde com rates.BRL")
    void getUsdToBrlRate_deveRetornarCotacao() {
        FrankfurterProvider provider = new FrankfurterProvider(webClient, properties);
        Map<String, Object> rates = new HashMap<>();
        rates.put("BRL", "5.40");
        Map<String, Object> body = new HashMap<>();
        body.put("rates", rates);

        when(properties.getFrankfurterUrl()).thenReturn("https://frankfurter");
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(any(String.class))).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(any(org.springframework.core.ParameterizedTypeReference.class))).thenReturn(Mono.just(body));

        BigDecimal rate = provider.getUsdToBrlRate();

        assertEquals(new BigDecimal("5.40"), rate);
    }

    @Test
    @DisplayName("deve lançar exceção quando rates.BRL não existe")
    void getUsdToBrlRate_deveFalharQuandoSemBrl() {
        FrankfurterProvider provider = new FrankfurterProvider(webClient, properties);
        Map<String, Object> rates = new HashMap<>();
        Map<String, Object> body = new HashMap<>();
        body.put("rates", rates);

        when(properties.getFrankfurterUrl()).thenReturn("https://frankfurter");
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(any(String.class))).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(any(org.springframework.core.ParameterizedTypeReference.class))).thenReturn(Mono.just(body));

        assertThrows(CotacaoIndisponivelException.class, provider::getUsdToBrlRate);
    }
}
