package com.cwg.billsnpay;

import com.cwg.billsnpay.domain.ServiceInputScheme;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 5/30/17 1:39 PM
 */
public class ServiceInputSchemeTest extends AbstractBaseTest {

    private static Logger LOGGER = LoggerFactory.getLogger(ServiceInputSchemeTest.class);

    @Test
    public void test_createDefaultSchemes(){


        List<ServiceInputScheme> serviceInputSchemeList = new ArrayList<>();

        LOGGER.debug("about to create the default schemes");


        serviceInputSchemeList.add(ServiceInputScheme.builder()
                .description("Users can only select from a predefined set of amounts")
                .name("Fixed")
                .status(AppConstant.NEW_ENTITY)
                .build());


        serviceInputSchemeList.add(ServiceInputScheme.builder()
                .description("Users can purchase amount he/she chooses")
                .name("Variable")
                .status(AppConstant.NEW_ENTITY)
                .build());

        LOGGER.debug("finished creating the schemes");

        serviceInputSchemeService.saveNew(serviceInputSchemeList, xUserService.getSystemAsCurrentLoggedInUser());




    }
}
