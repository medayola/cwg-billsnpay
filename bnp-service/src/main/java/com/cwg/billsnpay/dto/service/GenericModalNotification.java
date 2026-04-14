package com.cwg.billsnpay.dto.service;

import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 11 20,2016 7:57 PM
 */

@Builder
@Data
@ToString
public class GenericModalNotification implements Serializable{

    private String statusMessage;

    private boolean status;

}
