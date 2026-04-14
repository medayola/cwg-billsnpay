package com.cwg.billsnpay.dto.api;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 4/18/17 10:05 AM
 */
@Data
@Builder
public class ApiRegisteredNgo implements Serializable {

    private String id;

    private String name;

}
