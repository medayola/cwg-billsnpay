package com.cwg.billsnpay;

import com.cwg.billsnpay.domain.Biller;
import com.cwg.billsnpay.domain.Charge;
import com.cwg.billsnpay.domain.Currency;
import com.cwg.billsnpay.domain.SwitchPaymentResponseTrackJob;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.service.gen.SwitchPaymentResponseTrackJobService;
import org.junit.Assert;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import javax.inject.Inject;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 5/10/17 10:40 AM
 */
public class CurrencyServiceTest extends AbstractBaseTest {

    private static Logger LOGGER = LoggerFactory.getLogger(CurrencyServiceTest.class);

    @Inject
    SwitchPaymentResponseTrackJobService switchPaymentResponseTrackJobService;

    @Test
    public void test_something(){
        Page<SwitchPaymentResponseTrackJob> foundPage =
                switchPaymentResponseTrackJobService.getRepository()
                .findAllDueTriggers(ZonedDateTime.now(), new PageRequest(0,1));

        LOGGER.debug("finished searching for trans");

        LOGGER.debug("found {} ", foundPage.getContent());
    }

    @Test
    public void test_createConvinienceChargeForDollar() throws Exception{

        LOGGER.debug("about to create a convenience charge");

        Optional<Currency>
                dollars = currencyService.findByID(AppConstant.Currency.DOLLARS);


        Optional<Biller> foundBiller  =

                billerService.findByID("79CB7EAFEC3D4EC9876997B1F613B241");


            Currency currency = dollars.get();
            Biller biller = foundBiller.get();

            Charge charge =
                    chargeService.saveNew(Charge.builder()
                            .status(AppConstant.NEW_ENTITY)
                            .currency(currency)
                            .amount(new BigDecimal(0))
                            .hidden(true)
                            .biller(biller)
                            .name("Convenience fee $")
                            .build(),
                            null);

            Assert.assertNotNull(charge);



    }


    @Test
    public void test_createCurrencies(){

        LOGGER.debug("about to saved currencies");
        List<Currency> currencies = new ArrayList<>();

        currencies.add(Currency.builder()
                .status(AppConstant.NEW_ENTITY)
                .code("NGN")
                .hexCode("&#x20A6;")
                .name("Nigerian Naira")
                .symbol("₦")
                .build());

        currencies.add(Currency.builder()
                .status(AppConstant.NEW_ENTITY)
                .code("USD")
                .hexCode("&#x0024;")
                .name("United States Dollars")
                .symbol("$")
                .build());

        List<Currency> savedCurrencies =
                currencyService.saveNew(currencies, null);

        LOGGER.debug("finished saving currencies");
        Assert.assertEquals(2, savedCurrencies.size());




    }
}