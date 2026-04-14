package com.cwg.billsnpay;

import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 9/7/17 12:45 PM
 * -------------------------------------------------------------
 */

public class SysRevenueTypeTest extends AbstractBaseTest {

    private static Logger LOGGER = LoggerFactory.getLogger(SysRevenueTypeTest.class);

    @Test
    public void test_createDefRevenueTypes(){

        /*LOGGER.debug("about to create default sys revenue types");
        List<SysRevenueType> revenueTypeList  = new ArrayList<SysRevenueType>();

        revenueTypeList.add(SysRevenueType.builder()
                .name("Convenience Fee")
                .description("Revenue to be made by a Convenience fee which will be charged to the customer")
                .status(AppConstant.NEW_ENTITY)
                .build());

        revenueTypeList.add(SysRevenueType.builder()
                .name("Commission")
                .description("revenue to made from a Commission amount, which will be deducted from the total bill amount")
                .status(AppConstant.NEW_ENTITY)
                .build());

        LOGGER.debug("about to create the default revenue types proper");

        sysRevenueTypeService.saveNew(revenueTypeList, null);

        LOGGER.debug("finished creating the default revenue types");*/
    }
}
