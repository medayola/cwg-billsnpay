package com.cwg.billsnpay.dto.service;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 01 25,2017 9:03 AM
 */
@Data
@Builder
public class SettlementReportDto implements Serializable {

    private ArrayList<BillerSettlementSummaryDto> billerSettlementSummaryDtos;

    private ArrayList<BillerSettlementReportDetailsDto> billerSettlementReportDetailsDtos;

    @Override
    public String toString() {
        return "SettlementReportDto{" +
                "billerSettlementSummaryDtos=" + billerSettlementSummaryDtos +
                ", billerSettlementReportDetailsDtos=" + billerSettlementReportDetailsDtos +
                '}';
    }
}
