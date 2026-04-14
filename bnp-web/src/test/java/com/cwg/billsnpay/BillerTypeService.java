package com.cwg.billsnpay;

import com.cwg.billsnpay.domain.BillerType;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 02 27,2017 12:38 PM
 */
public class BillerTypeService extends AbstractBaseTest{

    private static Logger LOGGER = LoggerFactory.getLogger(BillerTypeService.class);

    @Test
    public void test_CreateBillerType(){

        LOGGER.debug("about creating default biller types");
        List<BillerType> billerTypeList  = new ArrayList<>();

        billerTypeList.add(BillerType.builder()
                .name("Commercial")
                .status(AppConstant.NEW_ENTITY)
                .description("Default biller type, can create commercial bills for individuals")
                .build());

        billerTypeList.add(BillerType.builder()
                .name("NGO")
                .status(AppConstant.NEW_ENTITY)
                .description("These are non profit organisations, that can use the system to create open donations")
                .build());

        billerTypeService.saveNew(billerTypeList,xUserService.getSystemAsCurrentLoggedInUser());

        LOGGER.debug("finished creating the default biller types");
    }
}
