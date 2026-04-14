package com.cwg.billsnpay.web.retrofit.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 11/24/17 11:34 AM
 * -------------------------------------------------------------
 */


@Data
public class FlwMeta implements Serializable {

    private String chargeResponse;

    @JsonProperty("ACCOUNTVALIDATIONRESPMESSAGE")
    private String ACCOUNTVALIDATIONRESPMESSAGE;

    private String chargeResponseMessage;

    @JsonProperty("ACCOUNTVALIDATIONRESPONSECODE")
    private String ACCOUNTVALIDATIONRESPONSECODE;

    @JsonProperty("VBVRESPONSECODE")
    private String VBVRESPONSECODE;

    @JsonProperty("VBVRESPONSEMESSAGE")
    private String VBVRESPONSEMESSAGE;



    @Override
    public String toString() {
        return "FlwMeta{" +
                "chargeResponse='" + chargeResponse + '\'' +
                ", ACCOUNTVALIDATIONRESPMESSAGE='" + ACCOUNTVALIDATIONRESPMESSAGE + '\'' +
                ", chargeResponseMessage='" + chargeResponseMessage + '\'' +
                ", ACCOUNTVALIDATIONRESPONSECODE='" + ACCOUNTVALIDATIONRESPONSECODE + '\'' +
                ", VBVRESPONSECODE='" + VBVRESPONSECODE + '\'' +
                ", VBVRESPONSEMESSAGE='" + VBVRESPONSEMESSAGE + '\'' +
                '}';
    }
}
