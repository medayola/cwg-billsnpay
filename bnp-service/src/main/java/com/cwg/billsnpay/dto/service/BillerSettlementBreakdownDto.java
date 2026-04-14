package com.cwg.billsnpay.dto.service;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 01 25,2017 7:08 PM
 */
@Data
@Builder
public class BillerSettlementBreakdownDto implements Serializable {

    private BillerSettlementSummaryDto billerSettlementSummaryDto;

    private BillerSettlementReportDetailsDto billerSettlementReportDetailsDto;
}
