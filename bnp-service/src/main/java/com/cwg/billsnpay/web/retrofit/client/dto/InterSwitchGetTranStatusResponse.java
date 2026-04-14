package com.cwg.billsnpay.web.retrofit.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 12 01,2016 9:17 AM
 */
@Data
public class InterSwitchGetTranStatusResponse implements Serializable {

    @JsonProperty(value = "Amount")
    private double Amount;

    @JsonProperty(value = "CardNumber")
    private String CardNumber;

    @JsonProperty(value = "MerchantReference")
    private String MerchantReference;

    @JsonProperty(value = "PaymentReference")
    private String PaymentReference;
    @JsonProperty(value = "RetrievalReferenceNumber")
    private String RetrievalReferenceNumber;
    @JsonProperty(value = "LeadBankCbnCode")
    private String LeadBankCbnCode;
    @JsonProperty(value = "LeadBankName")
    private String LeadBankName;
    @JsonProperty(value = "SplitAccounts")
    private String[] SplitAccounts;
    @JsonProperty(value = "TransactionDate")
    private String TransactionDate;
    @JsonProperty(value = "ResponseCode")
    private String ResponseCode;
    @JsonProperty(value = "ResponseDescription")
    private String ResponseDescription;

}
