package com.cwg.billsnpay.web.retrofit.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 1/3/18 3:27 PM
 * -------------------------------------------------------------
 */
@Data
public class FlwAccount implements Serializable {


    private String id;

    @JsonProperty("account_number")
    private String accountNumber;
    @JsonProperty("account_bank")
    private String accountBank;
    @JsonProperty("first_name")
    private String firstName;
    @JsonProperty("last_name")
    private String lastName;
    @JsonProperty("account_is_blacklisted")
    private int accountBlacklisted;
    @JsonProperty("createdAt")
    private String createdAt;
    @JsonProperty("updatedAt")
    private String updatedAt;
    @JsonProperty("deletedAt")

    private String deletedAt;

    @JsonProperty("account_token")
    private AccountToken accountToken;


}
