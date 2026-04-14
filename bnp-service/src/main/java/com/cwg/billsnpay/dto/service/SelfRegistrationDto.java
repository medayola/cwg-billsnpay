package com.cwg.billsnpay.dto.service;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 8/29/17 1:13 PM
 */

@Data
@Builder
public class SelfRegistrationDto implements Serializable {


    private String firstName;
    private String lastName;
    private String businessName;
    private String email;
    private String phoneNumber;

    @Override
    public String toString() {
        return "SelfRegistrationDto{" +
                "firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", businessName='" + businessName + '\'' +
                ", email='" + email + '\'' +
                '}';
    }
}
