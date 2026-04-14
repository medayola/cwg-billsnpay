package com.cwg.billsnpay.web.retrofit.client.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 11/24/17 11:36 AM
 * -------------------------------------------------------------
 */

@Data
public class FlwCardToken implements Serializable{

    private String embedtoken;

    private String shortcode;

    @Override
    public String toString() {
        return "FlwCardToken{" +
                "embedtoken='" + embedtoken + '\'' +
                ", shortcode='" + shortcode + '\'' +
                '}';
    }
}
