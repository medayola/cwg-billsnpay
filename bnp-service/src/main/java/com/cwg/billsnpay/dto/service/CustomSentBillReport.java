package com.cwg.billsnpay.dto.service;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 02 27,2017 4:16 PM
 */
@Data
@Builder
public class CustomSentBillReport implements Serializable {

    private int totalNumberPaid;

    private BigDecimal totalVolumePaid;

    @Override
    public String toString() {
        return "CustomSentBillReport{" +
                "totalNumberPaid=" + totalNumberPaid +
                ", totalVolumePaid=" + totalVolumePaid +
                '}';
    }
}
