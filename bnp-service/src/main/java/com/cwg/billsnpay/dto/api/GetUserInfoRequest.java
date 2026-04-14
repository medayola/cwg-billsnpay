package com.cwg.billsnpay.dto.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 6/8/17 1:06 PM
 */

@Data
@Builder
@AllArgsConstructor
public class GetUserInfoRequest implements Serializable {

    private String customerUserId;

    private String hash;

    @Override
    public String toString() {
        return "GetUserInfoRequest{" +
                "userId='" + customerUserId + '\'' +
                ", hash='" + hash + '\'' +
                '}';
    }
}
