package com.cwg.billsnpay.dto.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.ZonedDateTime;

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
public class BillerSettlementDto implements java.io.Serializable {

    private String id;

    private String settlementReference;

    private BigDecimal settlementAmount;

    private ZonedDateTime settlementDate;

    private String settlementStatusId;

    private String settlementModeId;

    private String billerId;

    private String description;

    @Override
    public String toString() {
        return "BillerSettlementDto{" +
                "settlementReference='" + settlementReference + '\'' +
                ", settlementAmount=" + settlementAmount +
                ", settlementDate=" + settlementDate +
                ", settlementStatusId='" + settlementStatusId + '\'' +
                ", settlementModeId='" + settlementModeId + '\'' +
                ", billerId='" + billerId + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}


