package br.com.tinnova.veiculosapi.service;

import br.com.tinnova.veiculosapi.exception.CotacaoIndisponivelException;
import br.com.tinnova.veiculosapi.service.exchange.ExchangeRateProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class CotacaoServiceTest {

    @Mock
    private RedisTemplate<String, String> redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @Mock
    private ExchangeRateProvider primaryProvider;

    @Mock
    private ExchangeRateProvider secondaryProvider;

    private CotacaoService cotacaoService;

    @BeforeEach
    void setUp() {
        cotacaoService = new CotacaoService(redisTemplate, List.of(primaryProvider, secondaryProvider));
        lenient().when(primaryProvider.getProviderName()).thenReturn("Primary");
        lenient().when(secondaryProvider.getProviderName()).thenReturn("Secondary");
    }

    @Test
    @DisplayName("getUsdToBrlRate deve retornar valor do cache quando disponível")
    void getUsdToBrlRate_deveRetornarValorDoCache_quandoDisponivel() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("usd_brl_rate")).thenReturn("5.25");

        BigDecimal rate = cotacaoService.getUsdToBrlRate();

        assertEquals(new BigDecimal("5.25"), rate);
        verify(primaryProvider, never()).getUsdToBrlRate();
        verify(secondaryProvider, never()).getUsdToBrlRate();
    }

    @Test
    @DisplayName("getUsdToBrlRate deve buscar do provider primário quando cache vazio")
    void getUsdToBrlRate_deveBuscarDoPrimario_quandoCacheVazio() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("usd_brl_rate")).thenReturn(null);
        when(primaryProvider.getUsdToBrlRate()).thenReturn(new BigDecimal("5.30"));

        BigDecimal rate = cotacaoService.getUsdToBrlRate();

        assertEquals(new BigDecimal("5.30"), rate);
        verify(primaryProvider).getUsdToBrlRate();
        verify(valueOperations).set(eq("usd_brl_rate"), eq("5.30"), any());
    }

    @Test
    @DisplayName("getUsdToBrlRate deve usar fallback quando provider primário falha")
    void getUsdToBrlRate_deveUsarFallback_quandoPrimarioFalha() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("usd_brl_rate")).thenReturn(null);
        when(primaryProvider.getUsdToBrlRate()).thenThrow(new CotacaoIndisponivelException("Primary indisponível"));
        when(secondaryProvider.getUsdToBrlRate()).thenReturn(new BigDecimal("5.35"));

        BigDecimal rate = cotacaoService.getUsdToBrlRate();

        assertEquals(new BigDecimal("5.35"), rate);
        verify(primaryProvider).getUsdToBrlRate();
        verify(secondaryProvider).getUsdToBrlRate();
    }

    @Test
    @DisplayName("getUsdToBrlRate deve lançar exceção quando todos os providers falham")
    void getUsdToBrlRate_deveLancarExcecao_quandoTodosProvidersFalham() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("usd_brl_rate")).thenReturn(null);
        when(primaryProvider.getUsdToBrlRate()).thenThrow(new CotacaoIndisponivelException("Primary indisponível"));
        when(secondaryProvider.getUsdToBrlRate()).thenThrow(new CotacaoIndisponivelException("Secondary indisponível"));

        CotacaoIndisponivelException ex = assertThrows(CotacaoIndisponivelException.class, cotacaoService::getUsdToBrlRate);

        assertTrue(ex.getMessage().contains("indisponíveis"));
    }

    @Test
    @DisplayName("convertBrlToUsd deve dividir pelo rate")
    void convertBrlToUsd_deveDividirPeloRate() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("usd_brl_rate")).thenReturn("5.00");

        BigDecimal result = cotacaoService.convertBrlToUsd(new BigDecimal("100.00"));

        assertEquals(new BigDecimal("20.0000"), result);
    }

    @Test
    @DisplayName("convertUsdToBrl deve multiplicar pelo rate")
    void convertUsdToBrl_deveMultiplicarPeloRate() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("usd_brl_rate")).thenReturn("5.00");

        BigDecimal result = cotacaoService.convertUsdToBrl(new BigDecimal("20.00"));

        assertEquals(new BigDecimal("100.00"), result);
    }
}
