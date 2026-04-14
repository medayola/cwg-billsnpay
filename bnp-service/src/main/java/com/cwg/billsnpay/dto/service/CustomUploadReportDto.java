package com.cwg.billsnpay.dto.service;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 02 21,2017 3:26 PM
 */

@Data
@Builder
public class CustomUploadReportDto implements Serializable {

    private String billName;

    private String uploadBatchId;

    private int numberOfConsumersBilled;

    private String uploadType;

    private String scheduledFrequency;

    private String currentStatus;

    private boolean isActive;

    private String nextScheduledUpload;

    private String lastUploadDate;

    private String uploadedOn;

    @Override
    public String toString() {
        return "CustomUploadReportDto{" +
                "billName='" + billName + '\'' +
                ", uploadBatchId='" + uploadBatchId + '\'' +
                ", numberOfConsumersBilled=" + numberOfConsumersBilled +
                ", uploadType='" + uploadType + '\'' +
                ", lastUploadDate='" + lastUploadDate + '\'' +
                ", uploadedOn='" + uploadedOn + '\'' +
                '}';
    }
}
