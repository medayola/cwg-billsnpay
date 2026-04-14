package com.cwg.billsnpay;

import com.cwg.billsnpay.domain.TemplateType;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.util.EnglishNumberToWords;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 7/4/17 12:47 PM
 */
public class TemplateTypeTest extends AbstractBaseTest  {

    private static Logger LOGGER = LoggerFactory.getLogger(TemplateTypeTest.class);


    @Test
    public void test_createTemplateTypeInvoice(){


        templateTypeService
                .saveNew(TemplateType.builder()
                        .name("Invoice")
                        .status(AppConstant.NEW_ENTITY)
                        .build(), null);
    }

    @Test
    public void test_BigIntRound(){

        LOGGER.debug("about to get a big int ");
        String formatted = "1,000.70";

        String stripped = formatted.replace(",","");

        LOGGER.debug("stripped is {} ", stripped);

        String whole = stripped.substring(0, stripped.indexOf('.'));
        LOGGER.debug("whole is {} ", whole);

        String fraction = stripped.substring(stripped.indexOf('.') + 1, stripped.length());

        LOGGER.debug("fraction is {} ", fraction);
        String s = "$ " + EnglishNumberToWords.convert( whole ) + " and "
                + EnglishNumberToWords.convert( fraction ) + " cents" ;


        LOGGER.debug("extracted : {} ", s);
    }
}
