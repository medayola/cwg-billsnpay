package com.cwg.billsnpay.web.retrofit.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.io.Serializable;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 2/23/18 2:48 PM
 * -------------------------------------------------------------
 */

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FlwV2Data implements Serializable {


    private String acctvpcmerchant;

    private String createdquarter;

    private String acctmessage;

    private String acctbusinessname;

    private String amount;

    private String paymentplan;

    private String createdday;

    private String created;

    private String paymenttype;

    private String authurl;

    private String acctalias;

    private String cycle;

    private String status;

    private String createddayname;

    private String chargemessage;

    private String appfee;

    private String createdyear;

    private String narration;

    private String merchantfee;

    private String createdweek;

    private String custemailprovider;

    private String chargecode;

    private String createdpmam;

    private String chargetype;

    private String orderref;

    private String fraudstatus;

    private String acctcontactperson;

    private String merchantbearsfee;

    private String createdhour;

    private String paymentpage;

    private String authmodel;

    private String currency;

    private String createddayispublicholiday;

    private String acctparent;

    private String acctbearsfeeattransactiontime;

    private String raveref;

    private String acctisliveapproved;

    private String acctcode;

    private String custnetworkprovider;

    private String vbvcode;

    private String amountsettledforthistransaction;

    private String custname;

    private String accountid;

    private String flwref;

    private String custphone;

    private String vbvmessage;

    private String paymentid;

    private String txref;

    private String createdmonth;

    private String chargedamount;

    private String devicefingerprint;

    private String ip;

    private String custcreated;

    private String customerid;

    private String createdminute;

    private String acctcountry;

    private String txid;

    private String createdyearisleap;

    private String custemail;

    private String createdmonthname;



}
