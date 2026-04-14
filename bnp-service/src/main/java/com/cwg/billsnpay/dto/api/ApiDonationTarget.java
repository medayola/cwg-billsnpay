package com.cwg.billsnpay.dto.api;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

import static com.fasterxml.jackson.annotation.JsonAutoDetect.Visibility.ANY;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 4/18/17 10:18 AM
 */


@Data
@Builder
@JsonAutoDetect(fieldVisibility = ANY)
public class ApiDonationTarget implements Serializable{

    private String id;

    private String name;

    private String description;

    private String amountDonatedSoFar;

    private String causeUrl;

    private String numberOfDonationsMade;

}
