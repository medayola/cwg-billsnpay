package com.cwg.billsnpay.dto.service;

import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 02 27,2017 3:50 PM
 */
@Builder
@Data
@ToString
public class CustomDonationBillDto implements Serializable {

    private String name;

    private String billId;

    private String url;

    private String currencyid;

    private String currencySymbol;

    private BigDecimal amountCollectedSoFar;

    private String formattedTotalAmountCollected;

    private String description;

    private String createdOn;

    private int totalNumberOfDonations;


    public String getUrl(){

        if(url != null){
           if(!url.contains("http://") && !url.contains("https://")) {
               return "http://" + url;
           }
        }

        return url;
    }
}
