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
public class UploadBatchHistoryDto implements java.io.Serializable {


    private String id;


    private String billTransactionId;


    private String  uploadBatchId;

    private ZonedDateTime uploadedDate;

    private String batchReference;



	public UploadBatchHistoryDto() {
	}


    @Override
    public String toString() {
        return "UploadBatchHistoryDto{" +
                "id='" + id + '\'' +
                ", billTransactionId='" + billTransactionId + '\'' +
                ", uploadBatchId='" + uploadBatchId + '\'' +
                ", uploadedDate=" + uploadedDate +
                ", batchReference='" + batchReference + '\'' +
                '}';
    }
}


