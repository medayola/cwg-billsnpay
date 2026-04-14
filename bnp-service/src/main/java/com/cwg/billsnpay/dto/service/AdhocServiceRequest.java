package com.cwg.billsnpay.dto.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 6/8/17 6:53 PM
 */
@AllArgsConstructor
@Data
@Builder
public class AdhocServiceRequest implements Serializable {

    private String phoneNumber;

    private String email;

    private String serviceId;

    private String customerUserId;

}
