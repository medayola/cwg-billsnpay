package com.cwg.billsnpay.dto.service;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 11 27,2016 5:29 AM
 */
@Data
public class QuickBillDto implements Serializable{


    private String uniqueId;
    private String firstName;
    private String lastName;
    private String nameOnInvoice;
    private String address;
    private String phoneNumber;
    private BigDecimal amount;
    private String email;
    private Date startDate;
    private Date dueDate;
    private String biilId;
    private String quickBillFlag;
    private String description;


    @Override
    public String toString() {
        return "QuickBillDto{" +
                "uniqueId='" + uniqueId + '\'' +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", nameOnInvoice='" + nameOnInvoice + '\'' +
                ", address='" + address + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", amount=" + amount +
                ", email='" + email + '\'' +
                '}';
    }
}
