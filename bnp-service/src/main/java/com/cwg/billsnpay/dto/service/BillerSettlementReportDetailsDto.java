package com.cwg.billsnpay.dto.service;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 01 25,2017 9:11 AM
 */

@Data
@Builder
public class BillerSettlementReportDetailsDto implements Serializable {

    private String billerName;

    private ArrayList<BillerReportTransactionDto> transactions;

    private String totalCwgRevenueFromBiller;

    private String totalOwedSettlementAmount;

}
