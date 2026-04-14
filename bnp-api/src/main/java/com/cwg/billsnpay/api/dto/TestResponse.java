package com.cwg.billsnpay.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 1/15/18 3:32 PM
 * -------------------------------------------------------------
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TestResponse implements Serializable {

    private String response;

    private String message;
}
