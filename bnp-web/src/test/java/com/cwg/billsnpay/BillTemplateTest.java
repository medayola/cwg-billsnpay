package com.cwg.billsnpay;

import com.cwg.billsnpay.domain.OfflineServiceNotificationJob;
import com.cwg.billsnpay.domain.Service;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.util.Assert;

import java.util.List;
import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 7/5/17 10:09 PM
 */
public class BillTemplateTest extends AbstractBaseTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(BillTemplateTest.class);


    @Test
    public void test_createBillInvoice() throws Exception{


       xDocumentGeneratorService.generateInvoice("/home/dusty/Documents/BillsNPay/receipts/",
               "3358C62413524268864B4E0B98EAE4A2");

    }

    @Test
    public void createServiceTracker(){


        List<Service> serviceList =  serviceService.findAll();
        LOGGER.debug("about creating tracker");

        Optional<OfflineServiceNotificationJob> found =
                xOfflineServiceNotificationJobService.createOfflineServiceNotificationJob(serviceList.get(0));

        LOGGER.debug("after creating tracker");


        Assert.isTrue(found.isPresent());

        List<OfflineServiceNotificationJob>  list = offlineServiceNotificationJobService.findAll();

        LOGGER.debug("asserting that database is not empty after saving tracker");



        Assert.notEmpty(list);



    }

/*
    @Test
    public void testRequeryTransaction(){


        LOGGER.debug("about to requery a transaction " +
                "");

        FlutterwaveRequeryResponse requeryResponse =
                flutterwaveService.requeryTransaction("WEB-5850801592862629019");

        boolean isRequestSuccessgful = false;

        if(requeryResponse.getRequeryResponseData() !=null &&
                "00".equalsIgnoreCase(requeryResponse.getRequeryResponseData().getChargecode())
                && "WEB-5850801592862629019".equalsIgnoreCase(requeryResponse.getRequeryResponseData().getTxref())){
            isRequestSuccessgful = true;

        }
        Assert.isTrue(isRequestSuccessgful);
    }
*/


    @Test
    public void test_service(){

        Page<Service> page =
                serviceService.getRepository().findAllByNameLike("%dstv%", new PageRequest(0, 20));

        Assert.notEmpty(page.getContent());
    }
}
