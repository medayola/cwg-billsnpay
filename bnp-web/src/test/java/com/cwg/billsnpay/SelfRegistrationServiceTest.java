package com.cwg.billsnpay;

import com.cwg.billsnpay.domain.Biller;
import com.cwg.billsnpay.dto.service.SelfRegistrationDto;
import org.junit.Assert;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 8/29/17 1:43 PM
 */
public class SelfRegistrationServiceTest extends AbstractBaseTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(SelfRegistrationServiceTest.class);

    @Test
    public void test_selfCreateNewBiller() throws Exception{

        LOGGER.debug("about to create a new biller");

        Optional<Biller> createdBiller =
                xBillerService.selfSignUpBiller(SelfRegistrationDto.builder()
                .businessName("A very Interesting Biz")
                .email("interesting-biz@gmail.com")
                .firstName("chidum")
                .lastName("ekwueme")
                .phoneNumber("080333888999")
                .build());

        Assert.assertTrue(createdBiller.isPresent());
    }
}
