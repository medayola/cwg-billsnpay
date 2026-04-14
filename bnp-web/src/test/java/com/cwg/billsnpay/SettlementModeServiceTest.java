package com.cwg.billsnpay;

import com.cwg.billsnpay.domain.AppUser;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 01 24,2017 4:53 AM
 */
public class SettlementModeServiceTest extends AbstractBaseTest {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(SettlementModeServiceTest.class);


    @Test
    public void test(){

       List<AppUser> appUserList =
                        xUserService
                                .findUsersWithRole(AppConstant.RoleConstant.ROLE_RECEIVE_SETTLEMENT_REPORT_VIA_EMAIL);

        LOGGER.debug("this are the appusers with the role receive settlement alert ");

        for(AppUser appUser : appUserList){

            LOGGER.debug("appUser {} ", appUser.getId());
        }

    }
}
