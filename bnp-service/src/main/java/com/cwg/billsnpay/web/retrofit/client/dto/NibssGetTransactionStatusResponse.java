package com.cwg.billsnpay.web.retrofit.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author Josiah Adetayo
 * @Email j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created January 1/14/2017 8:50 AM
 */
@Data
public class NibssGetTransactionStatusResponse implements Serializable {

    @JsonProperty(value = "TransactionId")
    private String TransactionId;

    @JsonProperty(value = "ResponseDesc")
    private String ResponseDesc;

    @JsonProperty(value = "CPAYRef")
    private String CPAYRef;

    @JsonProperty(value = "ResponseCode")
    private String ResponseCode;

     @JsonProperty(value = "Hash")
    private String Hash;

     @JsonProperty(value = "Amount")
    private String Amount;

     @JsonProperty(value = "BankCode")
    private String BankCode;

    @JsonProperty(value = "Currency")
    private String Currency;

    @JsonProperty(value = "ProductId")
    private String ProductId;

    @JsonProperty(value = "TransDate")
    private String TransDate;

    @JsonProperty(value = "ClientId")
    private String ClientId;

    @JsonProperty(value = "nibssRef")
    private String nibssRef;





}
