package com.cwg.billsnpay.web.retrofit.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 11/17/17 5:00 PM
 * -------------------------------------------------------------
 */

@Data
@Builder
public class FlutterwaveRequeryRequest implements Serializable{

    @JsonProperty(value = "tx_ref")
    private String transactionReference;

    @JsonProperty(value = "SECKEY")
    private String flutterwaveSecretKey;


    @Override
    public String toString() {
        return "FlutterwaveRequeryRequest{" +
                "transactionReference='" + transactionReference + '\'' +
                '}';
    }
}
