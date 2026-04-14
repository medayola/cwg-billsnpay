package com.cwg.billsnpay.dto.service;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 01 25,2017 2:40 PM
 */

@Data
@Builder
public class PerformBillerSettlementDto implements Serializable {

    private String billerSettlementId;

    private String settlementModeId;

    private String description;

    private String settlementReference;


    @Override
    public String toString() {
        return "PerformBillerSettlementDto{" +
                "billerSettlementId='" + billerSettlementId + '\'' +
                ", settlementModeId='" + settlementModeId + '\'' +
                ", description='" + description + '\'' +
                ", settlementReference='" + settlementReference + '\'' +
                '}';
    }
}
