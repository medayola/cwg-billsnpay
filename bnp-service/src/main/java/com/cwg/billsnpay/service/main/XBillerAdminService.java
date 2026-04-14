package com.cwg.billsnpay.service.main;

import com.cwg.billsnpay.domain.AppUser;
import com.cwg.billsnpay.domain.Biller;
import com.cwg.billsnpay.domain.BillerAdmin;
import com.cwg.billsnpay.dto.service.CustomBillerAdminDto;
import com.cwg.billsnpay.exception.UserAlreadyAssignedABillerException;
import com.cwg.billsnpay.security.domain.XCurrentAppUserDto;

import java.util.List;
import java.util.Optional;
/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 02 10,2017 10:47 AM
 */
public interface XBillerAdminService {

    Optional<BillerAdmin> createBillerAdmin(CustomBillerAdminDto customBillerAdminDto, Biller biller,
                                            XCurrentAppUserDto xCurrentAppUserDto) throws UserAlreadyAssignedABillerException;

    List<BillerAdmin> getBillerAdmins(Biller biller);

    AppUser removeBillerAdmin(BillerAdmin billerAdmin);
}
