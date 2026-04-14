package com.cwg.billsnpay.dto.domain;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 02 28,2017 11:38 AM
 */

@Builder
@Data
public class DonationTempDto implements Serializable {


    private String id;

    private String billId;

    private String phoneNumber;

    private BigDecimal donationAmount;

    private Character recurrentFlag;

    private Character recurrentFrequency;

    private String email;

    private Character status;

    private String checksum;

    @Override
    public String toString() {
        return "DonationTempDto{" +
                "id='" + id + '\'' +
                ", billId='" + billId + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", donationAmount=" + donationAmount +
                ", recurrentFlag=" + recurrentFlag +
                ", recurrentFrequency=" + recurrentFrequency +
                ", email='" + email + '\'' +
                ", status=" + status +
                ", checksum='" + checksum + '\'' +
                '}';
    }
}
