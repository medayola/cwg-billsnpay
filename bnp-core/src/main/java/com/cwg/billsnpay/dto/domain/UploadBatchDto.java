package com.cwg.billsnpay.dto.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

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
public class UploadBatchDto implements java.io.Serializable {


    private String id;

    private Character recurrentFlag;

    private Character recurrentFrequency;

    private ZonedDateTime batchStartDate;

    private ZonedDateTime batchEndDate;

    private ZonedDateTime currentUpdateDate;

    private String billId;

    private String billHeaderTemplate;

    private String customBillHeader;


	public UploadBatchDto() {
	}


    @Override
    public String toString() {
        return "UploadBatchDto{" +
                "id='" + id + '\'' +
                ", recurrentFlag='" + recurrentFlag + '\'' +
                ", recurrentFrequency='" + recurrentFrequency + '\'' +
                ", batchStartDate=" + batchStartDate +
                ", batchEndDate=" + batchEndDate +
                ", billId='" + billId + '\'' +
                ", billHeaderTemplate='" + billHeaderTemplate + '\'' +
                ", customBillHeader='" + customBillHeader + '\'' +
                '}';
    }
}


