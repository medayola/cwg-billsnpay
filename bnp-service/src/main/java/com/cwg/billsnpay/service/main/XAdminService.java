package com.cwg.billsnpay.service.main;

import com.cwg.billsnpay.domain.AppUser;
import com.cwg.billsnpay.dto.service.AdminUserDto;
import com.cwg.billsnpay.security.domain.XCurrentAppUserDto;

import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 01 23,2017 4:34 PM
 */
public interface XAdminService {

    Optional<AppUser> createAdminUser(AdminUserDto adminUserDto, XCurrentAppUserDto xCurrentAppUserDto);
}
