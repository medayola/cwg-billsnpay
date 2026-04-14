package com.cwg.billsnpay.dto.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created
 * : 5/15/17 2:46 PM
 */

@Builder
@Data
@AllArgsConstructor
public class GenericResponseDto implements Serializable {

    private String status;

    @Override
    public String toString() {
        return "GenericResponseDto{" +
                "status='" + status + '\'' +
                '}';
    }
}
