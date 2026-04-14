package com.cwg.billsnpay.dto.service;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 5/12/17 12:02 PM
 */

@Data
@Builder
public class FailedProcessorResponseDto implements Serializable{

    private String failureReason;

    private String paymentDescription;

    private String retryUrl;

    @Override
    public String toString() {
        return "FailedProcessorResponseDto{" +
                "failureReason='" + failureReason + '\'' +
                ", paymentDescription='" + paymentDescription + '\'' +
                ", retryUrl='" + retryUrl + '\'' +
                '}';
    }
}
