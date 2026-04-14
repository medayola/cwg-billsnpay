package com.cwg.billsnpay.web.retrofit.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.io.Serializable;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 2/23/18 2:47 PM
 * -------------------------------------------------------------
 */

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FlutterwaveRequeryV2Response implements Serializable {

    private String message;

    private String status;

    private FlwV2Data data;


}
