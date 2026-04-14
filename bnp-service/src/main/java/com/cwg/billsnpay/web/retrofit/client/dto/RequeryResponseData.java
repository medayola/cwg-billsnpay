package com.cwg.billsnpay.web.retrofit.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Arrays;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 11/17/17 4:57 PM
 * -------------------------------------------------------------
 */

@Data
public class RequeryResponseData implements Serializable {

    private String merchantbearsfee;

    private String chargeback_status;

    private String transaction_type;

    private String charged_amount;

    private String[] meta;

    private FlwMeta flwMeta;

    private String id;

    private String amount;

    private String addon_id;

    private String createdAt;

    private String deletedAt;

    private String markupFee;

    @JsonProperty("card")
    private FlwCard card;

    private String device_fingerprint;

    private String merchant_id;

    private String transaction_currency;

    private String cycle;

    private String fraud_status;

    private String charge_type;

    private String status;

    private String settlement_token;

    @JsonProperty("customer.createdAt")
    private String customerCreatedAt;

    private String tx_ref;

    private String payment_entity;
    @JsonProperty("customer.AccountId")
    private String accountId;

    @JsonProperty("account")
    private FlwAccount flwAccount;

    @JsonProperty("customer.email")
    private String email;

    @JsonProperty("customer.phone")
    private String phone;

    private String ip;

    private String flw_ref;

    private String appfee;

    private String updatedAt;

    private String system_type;

    @JsonProperty("customer.deletedAt")
    private String customerDeletedAt;

    @JsonProperty("customer.customertoken")
    private String customertoken;

    private String narration;

    private String merchantfee;

    private String order_ref;

    @JsonProperty("customer.id")
    private String customerId;

    private String is_live;

    private String payment_id;

    @JsonProperty("customer.updatedAt")
    private String customerUpdatedAt;

    @JsonProperty("customer.fullName")
    private String customerFullName;

    private String transaction_processor;

    private String rave_ref;

    @Override
    public String toString() {
        return "RequeryResponseData{" +
                "merchantbearsfee='" + merchantbearsfee + '\'' +
                ", chargeback_status='" + chargeback_status + '\'' +
                ", transaction_type='" + transaction_type + '\'' +
                ", charged_amount='" + charged_amount + '\'' +
                ", meta=" + Arrays.toString(meta) +
                ", flwMeta=" + flwMeta +
                ", id='" + id + '\'' +
                ", amount='" + amount + '\'' +
                ", addon_id='" + addon_id + '\'' +
                ", createdAt='" + createdAt + '\'' +
                ", deletedAt='" + deletedAt + '\'' +
                ", markupFee='" + markupFee + '\'' +
                ", card=" + card +
                ", device_fingerprint='" + device_fingerprint + '\'' +
                ", merchant_id='" + merchant_id + '\'' +
                ", transaction_currency='" + transaction_currency + '\'' +
                ", cycle='" + cycle + '\'' +
                ", fraud_status='" + fraud_status + '\'' +
                ", charge_type='" + charge_type + '\'' +
                ", status='" + status + '\'' +
                ", settlement_token='" + settlement_token + '\'' +
                ", customerCreatedAt='" + customerCreatedAt + '\'' +
                ", tx_ref='" + tx_ref + '\'' +
                ", payment_entity='" + payment_entity + '\'' +
                ", accountId='" + accountId + '\'' +
                ", flwAccount=" + flwAccount +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", ip='" + ip + '\'' +
                ", flw_ref='" + flw_ref + '\'' +
                ", appfee='" + appfee + '\'' +
                ", updatedAt='" + updatedAt + '\'' +
                ", system_type='" + system_type + '\'' +
                ", customerDeletedAt='" + customerDeletedAt + '\'' +
                ", customertoken='" + customertoken + '\'' +
                ", narration='" + narration + '\'' +
                ", merchantfee='" + merchantfee + '\'' +
                ", order_ref='" + order_ref + '\'' +
                ", customerId='" + customerId + '\'' +
                ", is_live='" + is_live + '\'' +
                ", payment_id='" + payment_id + '\'' +
                ", customerUpdatedAt='" + customerUpdatedAt + '\'' +
                ", customerFullName='" + customerFullName + '\'' +
                ", transaction_processor='" + transaction_processor + '\'' +
                ", rave_ref='" + rave_ref + '\'' +
                '}';
    }
}
