package com.cwg.billsnpay.dto.domain;

import lombok.Builder;
import lombok.Data;

import java.time.ZonedDateTime;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 6/12/17 2:27 PM
 */

@Builder
@Data
public class SwitchPaymentResponseTrackJobDto implements java.io.Serializable {


    private String id;

    private int retryCount;

    private ZonedDateTime triggerTime;

    private Character status;

    private String checksum;

    private String switchBillPaymentId;


    @Override
    public String toString() {
        return "SwitchPaymentResponseTrackJobDto{" +
                "retryCount=" + retryCount +
                ", triggerTime=" + triggerTime +
                ", status=" + status +
                ", checksum='" + checksum + '\'' +
                ", switchBillPaymentId='" + switchBillPaymentId + '\'' +
                '}';
    }
}
