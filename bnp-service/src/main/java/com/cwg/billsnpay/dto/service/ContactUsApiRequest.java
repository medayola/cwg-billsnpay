package com.cwg.billsnpay.dto.service;

import lombok.Data;

import java.io.Serializable;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 9/12/17 11:29 AM
 * -------------------------------------------------------------
 */

@Data
public class ContactUsApiRequest implements Serializable {

    private String name;

    private String phone;

    private String email;

    private String subject;

    private String message;

    @Override
    public String toString() {
        return "ContactUsApiRequest{" +
                "name='" + name + '\'' +
                ", phone='" + phone + '\'' +
                ", email='" + email + '\'' +
                ", subject='" + subject + '\'' +
                ", message='" + message + '\'' +
                '}';
    }
}
