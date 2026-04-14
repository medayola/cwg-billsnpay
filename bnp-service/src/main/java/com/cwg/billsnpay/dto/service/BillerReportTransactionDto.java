package com.cwg.billsnpay.dto.service;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 01 25,2017 9:15 AM
 */
@Data
@Builder
public class BillerReportTransactionDto implements Serializable {

    private String transactionReference;

    private String amountPaid;

    private String customerName;

    private String tranDate;

    private String calculatedProcessingFee;

    private String cwgRevenue;

    private String settlementAmount;

}
