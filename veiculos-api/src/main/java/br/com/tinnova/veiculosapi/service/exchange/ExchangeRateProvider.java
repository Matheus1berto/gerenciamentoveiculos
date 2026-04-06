package br.com.tinnova.veiculosapi.service.exchange;

import java.math.BigDecimal;

public interface ExchangeRateProvider {
    String getProviderName();
    BigDecimal getUsdToBrlRate();
}
