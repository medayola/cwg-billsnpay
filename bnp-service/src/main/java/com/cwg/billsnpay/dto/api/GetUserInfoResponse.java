package com.cwg.billsnpay.dto.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.HashMap;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 6/8/17 1:01 PM
 */

@Data
@Builder
@AllArgsConstructor
public class GetUserInfoResponse implements Serializable {

    private boolean validCustomer;

    private String validationMessage;

    private String customerUserId;

    private String customerAccountName;

    private String customerAccountNameHeader;

    private HashMap<String, String> extraFields;

    private String hash;


    @Override
    public String toString() {
        return "GetUserInfoResponse{" +
                "validCustomer=" + validCustomer +
                ", validationMessage='" + validationMessage + '\'' +
                ", customerUserId='" + customerUserId + '\'' +
                ", customerAccountName='" + customerAccountName + '\'' +
                ", customerAccountNameHeader='" + customerAccountNameHeader + '\'' +
                ", extraFields=" + extraFields +
                ", hash='" + hash + '\'' +
                '}';
    }
}
