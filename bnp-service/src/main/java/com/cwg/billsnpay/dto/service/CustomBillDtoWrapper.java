package com.cwg.billsnpay.dto.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Author Josiah Adetayo
 * @Email j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created November 11/25/2016 2:59 PM
 */
@Data
@Builder
@AllArgsConstructor
public class CustomBillDtoWrapper implements java.io.Serializable {

    private static final long serialVersionUID = 8941740394134552821L;

    CustomBillDto customBillDto;
    BigDecimal amountPayable;
    String transactionCurrencySymbol;

    @Override
    public String toString() {
        return "CustomBillDtoWrapper{" +
                "customBillDto=" + customBillDto +
                ", amountPayable=" + amountPayable +
                '}';
    }
}
