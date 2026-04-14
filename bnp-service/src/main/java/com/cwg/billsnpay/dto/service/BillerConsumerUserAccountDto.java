package com.cwg.billsnpay.dto.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * @Author Josiah Adetayo
 * @Email j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created November 11/17/2016 4:29 PM
 */
@Data
@Builder
@AllArgsConstructor
public class BillerConsumerUserAccountDto implements java.io.Serializable {

    private static final long serialVersionUID = 8941748435134552821L;

    /**
     * The properties for the user and user details
     */
    private String email;
    private String password;
    // User details
    private String firstName;
    private String middleName;
    private String lastName;
    private String phoneNumber;
    //Picture Upload
    private String fileName;
    private String fileType;
    // User Address
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String street;
    // User State and LGA
    private String stateId;
    private String lgaId;

    private String senderId;
    private String billerType;

    //Biller
    private String billerName;
    private String billerDescription;
    private String accountNumber;
    private String accountName;
    private String bankId;
    private String settlementStrategyId;

    public BillerConsumerUserAccountDto(){}


    @Override
    public String toString() {
        return "BillerConsumerUserAccountDto{" +
                "email='" + email + '\'' +
                ", password='" + password + '\'' +
                ", firstName='" + firstName + '\'' +
                ", middleName='" + middleName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", fileName='" + fileName + '\'' +
                ", fileType='" + fileType + '\'' +
                ", addressLine1='" + addressLine1 + '\'' +
                ", addressLine2='" + addressLine2 + '\'' +
                ", city='" + city + '\'' +
                ", street='" + street + '\'' +
                ", stateId='" + stateId + '\'' +
                ", lgaId='" + lgaId + '\'' +
                ", senderId='" + senderId + '\'' +
                ", billerName='" + billerName + '\'' +
                ", billerDescription='" + billerDescription + '\'' +
                ", accountNumber='" + accountNumber + '\'' +
                ", accountName='" + accountName + '\'' +
                ", bankId='" + bankId + '\'' +
                ", settlementStrategyId='" + settlementStrategyId + '\'' +
                '}';
    }
}
