package com.cwg.billsnpay.dto.service;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 5/11/17 2:15 PM
 */

@Builder
@Data
public class SwitchResponseDto implements Serializable{

    private boolean isSuccessful;

    private Object parsedResponse;

    private String switchName;

    private String responseDescription;

}
