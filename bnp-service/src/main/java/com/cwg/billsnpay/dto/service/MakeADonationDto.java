package com.cwg.billsnpay.dto.service;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 02 27,2017 6:01 PM
 */
@Builder
@Data
public class MakeADonationDto implements Serializable {

    private String email;

    private String phoneNumber;

    private BigDecimal amount;

    private String firstName;

    private String lastName;

    private boolean remainAnonymous;

    private String billId;

    private int numberOfPayments;

    private String currencyId;

    private Character recurrentFlag;

    private Character recurrentFrequency;

    private String referrerID;

    @Override
    public String toString() {
        return "MakeADonationDto{" +
                "email='" + email + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", amount=" + amount +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", remainAnonymous=" + remainAnonymous +
                ", billId='" + billId + '\'' +
                ", numberOfPayments=" + numberOfPayments +
                ", currencyId='" + currencyId + '\'' +
                ", recurrentFlag=" + recurrentFlag +
                ", recurrentFrequency=" + recurrentFrequency +
                ", referrerID='" + referrerID + '\'' +
                '}';
    }
}
