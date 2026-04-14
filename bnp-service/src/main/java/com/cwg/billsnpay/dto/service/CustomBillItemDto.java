package com.cwg.billsnpay.dto.service;

import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 11 28,2016 11:32 AM
 */
@Data
@ToString
@Builder
public class CustomBillItemDto implements Serializable {

    private String name;
    private String description;
    private BigDecimal amount;
    private String formattedAmountWithCurrency;

    @Override
    public String
    toString() {
        return "CustomBillItemDto{" +
                "name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", amount=" + amount +
                ", formattedAmountWithCurrency='" + formattedAmountWithCurrency + '\'' +
                '}';
    }
}
