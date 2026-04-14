package com.cwg.billsnpay.dto.service;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.time.ZonedDateTime;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 01 25,2017 9:05 AM
 */
@Builder
@Data
public class BillerSettlementSummaryDto implements Serializable {

    private String billerSettlementId;

    private String billerName;

    private String accountName;

    private String accountNumber;

    private String bank;

    private String settlementAmount;

    private String settlementReference;

    private String settlementMode;

    private String settlementModeId;

    private ZonedDateTime createdDate;

    private String formattedDate;

    private ZonedDateTime settledDate;

    private String settledBy;

    private String settledByFullName;

    private String formattedSettledDate;

    @Override
    public String toString() {
        return "BillerSettlementSummaryDto{" +
                "billerName='" + billerName + '\'' +
                ", accountName='" + accountName + '\'' +
                ", accountNumber='" + accountNumber + '\'' +
                ", bank='" + bank + '\'' +
                ", settlementAmount='" + settlementAmount + '\'' +
                '}';
    }
}

