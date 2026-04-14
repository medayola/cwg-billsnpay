package com.cwg.billsnpay.dto.service;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 9/12/17 11:29 AM
 * -------------------------------------------------------------
 */
@Data
@Builder
public class ContactUsApiResponse implements Serializable{

    private String sent;

    @Override
    public String toString() {
        return "ContactUsApiResponse{" +
                "sent='" + sent + '\'' +
                '}';
    }
}
