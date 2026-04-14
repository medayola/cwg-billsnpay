package com.cwg.billsnpay.dto.service;

import com.google.gson.annotations.SerializedName;
import lombok.Data;

import java.io.Serializable;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 5/11/17 2:16 PM
 */
@Data
public class RavePayDebitResponseDto implements Serializable {


    private String message;

    private String status;

    private Data data;

    @lombok.Data
    public class Data{

        private int merchantbearsfee;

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

        private Card card;

        private String device_fingerprint;

        private String merchant_id;

        private String transaction_currency;

        private String cycle;

        private String fraud_status;

        private String status;

        private String settlement_token;

        private String charge_type;

        @SerializedName("customer.createdAt")
        private String customerCreatedAt;

        private String tx_ref;

        private String payment_entity;

        @SerializedName("customer.AccountId")
        private String customerAccountId;

        @SerializedName("customer.email")
        private String customerEmail;

        @SerializedName("customer.phone")
        private String customerPhone;

        private String ip;

        private String flw_ref;

        private String appfee;

        private String updatedAt;

        private String system_type;

        @SerializedName("customer.deletedAt")
        private String customerDeletedAt;

        private String narration;

        private String merchantfee;

        @SerializedName("customer.id")
        private String customerId;

        private int is_live;

        private String payment_id;

        @SerializedName("customer.updatedAt")
        private String customerUpdatedAt;

        @SerializedName("customer.fullName")
        private String customerFullName;

        private String transaction_processor;

        @lombok.Data
        public class Card{

            private String cardBIN;

            @SerializedName("card_tokens")
            private CardToken[] cardTokens;

            private String brand;

            @lombok.Data
            public class CardToken{

                private String embedtoken;

                private String shortcode;
            }
        }


        @lombok.Data
        public class FlwMeta{

            private String chargeResponse;

            @SerializedName("ACCOUNTVALIDATIONRESPMESSAGE")
            private String accountValidationResponseMessage;

            private String chargeResponseMessage;

            @SerializedName("ACCOUNTVALIDATIONRESPONSECODE")
            private String accountValidationResponseCode;

            @SerializedName("VBVRESPONSECODE")
            private String vbvResponseCode;

            @SerializedName("VBVRESPONSEMESSAGE")
            private String vbvResponseMessage;

        }
    }



}
