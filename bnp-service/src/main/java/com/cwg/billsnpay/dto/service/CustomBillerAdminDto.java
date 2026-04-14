package com.cwg.billsnpay.dto.service;

import lombok.Data;

import java.io.Serializable;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 02 10,2017 12:56 PM
 */
@Data
public class CustomBillerAdminDto implements Serializable {

    private String userId;

    private String firstName;

    private String lastName;

    private String middleName;

    private String email;

    private String phoneNumber;

    @Override
    public String toString() {
        return "BillerAdminDto{" +
                "userId='" + userId + '\'' +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", middleName='" + middleName + '\'' +
                ", email='" + email + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                '}';
    }
}
