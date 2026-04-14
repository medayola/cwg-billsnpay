package com.cwg.billsnpay.dto.service;

import com.cwg.billsnpay.domain.AppUser;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 01 23,2017 3:56 PM
 *
 * wrapper to hold the appuser dto
 */
@Data
@Builder
public class AppUserDtoWrapper implements Serializable {

    private AppUser appUser;

    private String group;

}
