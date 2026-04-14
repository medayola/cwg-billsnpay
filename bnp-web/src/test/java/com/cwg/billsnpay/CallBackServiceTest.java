package com.cwg.billsnpay;

import com.cwg.billsnpay.domain.Service;
import com.cwg.billsnpay.dto.api.CallBackRequest;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 5/30/17 1:39 PM
 */
public class CallBackServiceTest extends AbstractBaseTest {

    private static Logger LOGGER = LoggerFactory.getLogger(CallBackServiceTest.class);

    @Test
    public void test_performServiceCallback() throws Exception{


        LOGGER.debug("about to call callback service");

        Service found =
                serviceService.findByID("9969CE0669DD4DD9902460671C3D7155").orElseThrow(() -> new Exception("invalid service"));

        xBillerServiceService.addCallBackMessageToQueue(CallBackRequest.builder()
                        .amountPaid(new BigDecimal(400))
                        .clientId("aclientid")
                        .customerUserId("customerid")
                        .email("chidumekwueme@gmail.com")
                        .phoneNumber("phonenumber")
                        .transactionReference("transaction reference")
                        .build(),
                found);



    }
}
