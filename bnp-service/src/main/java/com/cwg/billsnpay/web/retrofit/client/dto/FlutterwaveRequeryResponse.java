package com.cwg.billsnpay.web.retrofit.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 11/17/17 4:56 PM
 * -------------------------------------------------------------
 */

@Data
public class FlutterwaveRequeryResponse implements Serializable{

    private String status;

    private String message;

    @JsonProperty(value = "data")
    private RequeryResponseData requeryResponseData;


}
