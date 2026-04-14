package com.cwg.billsnpay;

import com.cwg.billsnpay.domain.Currency;
import com.cwg.billsnpay.domain.CurrencyConversionRate;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.web.retrofit.client.InterswitchService;
import com.cwg.billsnpay.web.retrofit.client.dto.FlutterwaveRequeryV2Response;
import org.junit.Assert;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.Optional;


/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 5/10/17 4:39 PM
 */
public class CurrencyConversionRateServiceTest extends AbstractBaseTest {


    private static Logger LOGGER = LoggerFactory.getLogger(CurrencyConversionRateServiceTest.class);

    @Test
    public void test_flutterwaveRequery() throws Exception{

        FlutterwaveRequeryV2Response
        requeryResponse = flutterwaveService.requeryTransaction("AXS1053616257410107532");
        if(requeryResponse.getData() !=null &&
                ("00".equalsIgnoreCase(requeryResponse.getData().getChargecode()) ||
                        "0".equalsIgnoreCase(requeryResponse.getData().getChargecode()))

                &&

                "AXS1053616257410107532"
                        .equalsIgnoreCase(requeryResponse.getData().getTxref())

                && "successful".equalsIgnoreCase(requeryResponse.getData().getStatus())){

            LOGGER.debug("verified payment successful");


        }else if(requeryResponse.getData() == null ||
                InterswitchService.ERROR_NO_RESPONSE
                        .equalsIgnoreCase(requeryResponse.getData().getChargecode())){

            //process tracker no response
            LOGGER.error("no response will retry later");

        }else {

            LOGGER.error("failed response end of life");
        }

    }


   @Test
    public void test_createOneCurrencyRateConversionRate(){

        LOGGER.debug("about to create one currency conversion rate");

        Optional<Currency> naira =
                currencyService.findByID(AppConstant.Currency.NAIRA);

        Optional<Currency> dollar = currencyService.findByID(AppConstant.Currency.DOLLARS);

        CurrencyConversionRate currencyConversionRate = currencyConversionRateService
                .saveNew(CurrencyConversionRate.builder()
                        .status(AppConstant.NEW_ENTITY)
                        .baseCurrency(dollar.get())
                        .targetCurrency(naira.get())
                        .rate(new BigDecimal(340))
                        .build(), null);

        Assert.assertNotNull(currencyConversionRate);


    }


}
