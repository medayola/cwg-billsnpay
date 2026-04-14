package com.cwg.billsnpay.web.retrofit.client.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 6/13/17 12:52 PM
 */

@Data
public class NibbsRequeryTranResponse implements Serializable {


    private String transactionId;
    private String hash;
    private String amount;
    private String responseDesc;
    private String bankCode;

    //"responseCode": "000"
    private String responseCode;
    private String currency;
    private String nibssRef;
    private String productId;
    private String transDate;
    private String clientId;


    /**
     * "transactionId": "98367HJQ",
     * "hash": null,
     * "amount": "10000",
     * "responseDesc": "Approved by Financial Institution ",
     * "bankCode": "",  "responseCode": "000",
     * "currency": "566",  "nibssRef": "72339-0D0EA-47261-C2512",
     * "productId": "6012",  "transDate": "2017-06-05 13:49:35",
     * "clientId": "BillsNPayTest"
     */
}
