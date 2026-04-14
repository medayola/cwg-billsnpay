package com.cwg.billsnpay;

import com.cwg.billsnpay.domain.ServiceCategory;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 1/10/18 10:30 AM
 * -------------------------------------------------------------
 */

public class ServiceCategoryTest  extends AbstractBaseTest{


    private static final Logger LOGGER = LoggerFactory.getLogger(ServiceCategoryTest.class);


    @Test
    public void test_createServiceCategoryTest(){

        LOGGER.debug("create service category here =========");

        List<ServiceCategory> categoryList = new ArrayList<>();

        categoryList.add(ServiceCategory.builder()
                .name("category name")
                .description("description ")
                .status(AppConstant.NEW_ENTITY)
                .build());


        LOGGER.debug("about to save service category list");
        serviceCategoryService.saveNew(categoryList, xUserService.getSystemAsCurrentLoggedInUser());
        LOGGER.debug("finished saving the category list ");
    }

}
