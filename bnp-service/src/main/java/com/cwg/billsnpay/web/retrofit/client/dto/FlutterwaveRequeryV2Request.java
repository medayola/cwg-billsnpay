package com.cwg.billsnpay.web.retrofit.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 2/23/18 2:50 PM
 * -------------------------------------------------------------
 */

@Data
@Builder
public class FlutterwaveRequeryV2Request implements Serializable {


    @JsonProperty(value = "txref")
    private String txref;

    @JsonProperty(value = "SECKEY")
    private String SECKEY;

    @JsonProperty(value = "last_attempt")
    private String lastAttempt;


}
