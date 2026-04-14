package com.cwg.billsnpay.dto.service;

import lombok.Data;

import java.io.Serializable;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 01 23,2017 4:35 PM
 */

@Data
public class AdminUserDto  implements Serializable {

    private String userId;

    private String firstName;

    private String lastName;

    private String middleName;

    private String email;

    private String appGroupId;

    @Override
    public String toString() {
        return "AdminUserDto{" +
                "userId='" + userId + '\'' +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", middleName='" + middleName + '\'' +
                ", email='" + email + '\'' +
                ", appGroupId='" + appGroupId + '\'' +
                '}';
    }
}
