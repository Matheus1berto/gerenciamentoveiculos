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
class AwesomeApiProviderTest {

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
    @DisplayName("deve retornar cotação quando AwesomeAPI responde com USDBRL.bid")
    void getUsdToBrlRate_deveRetornarCotacao() {
        AwesomeApiProvider provider = new AwesomeApiProvider(webClient, properties);
        Map<String, String> usdbrl = new HashMap<>();
        usdbrl.put("bid", "5.30");
        Map<String, Map<String, String>> body = new HashMap<>();
        body.put("USDBRL", usdbrl);

        when(properties.getAwesomeApiUrl()).thenReturn("https://awesome");
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(any(String.class))).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(any(org.springframework.core.ParameterizedTypeReference.class))).thenReturn(Mono.just(body));

        BigDecimal rate = provider.getUsdToBrlRate();

        assertEquals(new BigDecimal("5.30"), rate);
    }

    @Test
    @DisplayName("deve lançar exceção quando resposta não contém USDBRL")
    void getUsdToBrlRate_deveFalharQuandoPayloadInvalido() {
        AwesomeApiProvider provider = new AwesomeApiProvider(webClient, properties);
        Map<String, Map<String, String>> body = new HashMap<>();

        when(properties.getAwesomeApiUrl()).thenReturn("https://awesome");
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(any(String.class))).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(any(org.springframework.core.ParameterizedTypeReference.class))).thenReturn(Mono.just(body));

        assertThrows(CotacaoIndisponivelException.class, provider::getUsdToBrlRate);
    }
}
