package com.cwg.billsnpay.dto.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

/**
 * added manually
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: Jan 24, 2017 3:03:49 AM
 * -------------------------------------------------------------
 */
@Data
@Builder
@AllArgsConstructor
public class BillerSettlementPaymentDto implements java.io.Serializable {


    private String id;

    private String paymentId;

    private String billerSettlementId;

    private BigDecimal calculatedEarnings;
    private BigDecimal calculatedProcessingCharge;
    private BigDecimal calculatedSettlementAmount;


    @Override
    public String toString() {
        return "BillerSettlementPaymentDto{" +
                "paymentId='" + paymentId + '\'' +
                ", billerSettlementId='" + billerSettlementId + '\'' +
                '}';
    }
}


