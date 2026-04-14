package com.cwg.billsnpay.dto;

import com.cwg.billsnpay.domain.Biller;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.time.ZonedDateTime;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 01 24,2017 11:41 AM
 */
@Data
@Builder
public class BillerSettlementJobWrapper implements Serializable {

    private Biller biller;

    private ZonedDateTime settlementDate;

    private String batchId;

    private int batchSize;

    @Override
    public String toString() {
        return "BillerSettlementJobWrapper{" +
                "biller=" + biller +
                ", settlementDate=" + settlementDate +
                ", batchId='" + batchId + '\'' +
                ", batchSize=" + batchSize +
                '}';
    }
}
