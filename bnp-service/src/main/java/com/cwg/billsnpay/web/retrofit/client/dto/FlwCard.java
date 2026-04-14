package com.cwg.billsnpay.web.retrofit.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Arrays;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 11/24/17 11:35 AM
 * -------------------------------------------------------------
 */

@Data
public class FlwCard implements Serializable {


    private String expirymonth;

    private String cardBIN;

    private String expiryyear;

    @JsonProperty("card_tokens")
    private FlwCardToken[] cardTokens;

    private String brand;

    private String last4digits;


    @Override
    public String toString() {
        return "FlwCard{" +
                "expirymonth='" + expirymonth + '\'' +
                ", cardBIN='" + cardBIN + '\'' +
                ", expiryyear='" + expiryyear + '\'' +
                ", cardTokens=" + Arrays.toString(cardTokens) +
                ", brand='" + brand + '\'' +
                ", last4digits='" + last4digits + '\'' +
                '}';
    }
}
