package br.com.tinnova.veiculosapi.service;

import br.com.tinnova.veiculosapi.exception.CotacaoIndisponivelException;
import br.com.tinnova.veiculosapi.service.exchange.ExchangeRateProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CotacaoService {

    private final RedisTemplate<String, String> redisTemplate;
    private final List<ExchangeRateProvider> providers;

    private static final String REDIS_KEY = "usd_brl_rate";
    private static final Duration CACHE_TTL = Duration.ofHours(1);

    public BigDecimal getUsdToBrlRate() {
        ValueOperations<String, String> ops = redisTemplate.opsForValue();
        String cached = ops.get(REDIS_KEY);

        if (cached != null) {
            log.debug("Cotação obtida do cache: {}", cached);
            return new BigDecimal(cached);
        }

        for (int i = 0; i < providers.size(); i++) {
            ExchangeRateProvider provider = providers.get(i);
            try {
                BigDecimal rate = provider.getUsdToBrlRate();
                ops.set(REDIS_KEY, rate.toString(), CACHE_TTL);
                return rate;
            } catch (CotacaoIndisponivelException e) {
                if (i < providers.size() - 1) {
                    log.warn("{} falhou, tentando próximo provider...", provider.getProviderName());
                } else {
                    log.error("Todos os provedores de cotação falharam");
                }
            }
        }

        throw new CotacaoIndisponivelException("Todos os provedores de cotação estão indisponíveis");
    }

    public BigDecimal convertBrlToUsd(BigDecimal priceBrl) {
        return priceBrl.divide(getUsdToBrlRate(), 4, RoundingMode.HALF_UP);
    }

    public BigDecimal convertUsdToBrl(BigDecimal priceUsd) {
        return priceUsd.multiply(getUsdToBrlRate()).setScale(2, RoundingMode.HALF_UP);
    }
}
