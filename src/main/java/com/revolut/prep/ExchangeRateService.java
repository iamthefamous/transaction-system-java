package com.revolut.prep;

import java.math.BigDecimal;

public interface ExchangeRateService {
    /**
     * Returns the rate to convert from currency A to currency B.
     * Example: getRate("USD", "EUR") might return 0.85
     */
    BigDecimal getRate(String fromCurrency, String toCurrency);
}