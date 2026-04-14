package com.cwg.billsnpay;

import com.cwg.billsnpay.web.retrofit.client.dto.InterSwitchGetTranStatusResponse;
import com.cwg.billsnpay.web.util.MessageDigestGenerator;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 12 01,2016 9:39 AM
 */
public class InterswitchSwitchTest extends AbstractBaseTest {

    private static Logger LOGGER = LoggerFactory.getLogger(InterswitchSwitchTest.class);

    @Test
    public void test_validateSentTransactionStatus(){
        LOGGER.debug("about to run interswitch transaction test");

        String tranReference = "HSR2323854";
        String amount = "10100";
        String productId = "6117";
        String macKey = "C6836DBCED52B1D18EF86FC7F7277B2CF0A859046A38D5866501CB06A82F1E4BB58AC13CF24D7C17F176BED8FCF392F81168630EFC0536C297EE2F9EFE2A3C6C";
        String hash = MessageDigestGenerator.computeHash(productId+tranReference+macKey);


        LOGGER.debug("generated hash is {} ", hash);


        InterSwitchGetTranStatusResponse response =
                interswitchService.getInterswitchTranStatus(productId,tranReference,amount, hash);

        LOGGER.debug("gotten response is {} ", response);

    }
}
