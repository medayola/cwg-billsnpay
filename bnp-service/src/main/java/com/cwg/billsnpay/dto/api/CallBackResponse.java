package com.cwg.billsnpay.dto.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 6/8/17 1:28 PM
 */

@Data
@AllArgsConstructor
@Builder
public class CallBackResponse  extends ApiResponse implements Serializable{

    private boolean acknowledged;

    private String hash;

    private boolean containsExtraReceiptData;

    private String extraReceiptData;

}
