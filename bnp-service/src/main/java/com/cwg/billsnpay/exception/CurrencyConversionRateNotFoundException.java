package com.cwg.billsnpay.exception;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 5/15/17 10:14 AM
 */
public class CurrencyConversionRateNotFoundException extends Exception {

    public CurrencyConversionRateNotFoundException(String message) {
        super(message);
    }

    public CurrencyConversionRateNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public CurrencyConversionRateNotFoundException(Throwable cause) {
        super(cause);
    }

    public CurrencyConversionRateNotFoundException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
