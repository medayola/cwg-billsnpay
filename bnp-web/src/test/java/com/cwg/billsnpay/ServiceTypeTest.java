package com.cwg.billsnpay;

import com.cwg.billsnpay.domain.ServiceType;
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
public class ServiceTypeTest extends AbstractBaseTest {

    private static Logger LOGGER = LoggerFactory.getLogger(ServiceTypeTest.class);

    @Test
    public void test_createSystemServiceTypes(){

        LOGGER.debug("about to create service types ");

        List<ServiceType> serviceTypes = new ArrayList<>();

        serviceTypes.add(ServiceType.builder().status(AppConstant.NEW_ENTITY)
                .name("Adhoc")
                .description("Utility service for users to pay for predefined services, can either use a call back or not ")
                .build());


        serviceTypes.add(ServiceType.builder().status(AppConstant.NEW_ENTITY)
                .name("Linked")
                .description("Linked, linked to a system already defined system template, users can use this " +
                        "to offset their bills as they are paid. does not support call back integration ")
                .build());

        serviceTypeService.saveNew(serviceTypes, null);


    }
}
