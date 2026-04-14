package com.cwg.billsnpay.dto.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 11/13/17 11:13 AM
 * -------------------------------------------------------------
 */

@Data
@Builder
@AllArgsConstructor
public class ServiceCallBackRequestDto implements Serializable {


    private String transactionReference;

    private Boolean transactionStatus;

    private String statusMessage;

    private String requestHash;

    @Override
    public String toString() {
        return "ServiceCallBackRequestDto{" +
                "transactionReference='" + transactionReference + '\'' +
                ", transactionStatus=" + transactionStatus +
                ", statusMessage='" + statusMessage + '\'' +
                '}';
    }
}
