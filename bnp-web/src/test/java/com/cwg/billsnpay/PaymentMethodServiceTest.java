package com.cwg.billsnpay;

import com.cwg.billsnpay.domain.AppFilePath;
import com.cwg.billsnpay.domain.Currency;
import com.cwg.billsnpay.domain.PaymentMethod;
import com.cwg.billsnpay.domain.PaymentMethodSupportedCurrency;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import org.junit.Assert;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 5/10/17 2:27 PM
 */
public class PaymentMethodServiceTest  extends AbstractBaseTest {

    private static Logger LOGGER = LoggerFactory.getLogger(PaymentMethodServiceTest.class);

    @Test
    public void test_createNigFlutterwaveProcessor(){

        AppFilePath appFilePath =
                appFilePathService.saveNew(AppFilePath.builder()
                        .fileName("access-bank-logo")
                        .fileType("png")
                        .status(AppConstant.NEW_ENTITY)
                        .build(), null);

        Assert.assertNotNull(appFilePath);


        PaymentMethod saveNew = paymentMethodService
                .saveNew(PaymentMethod.builder()
                                .status(AppConstant.NEW_ENTITY)
                                .name("Flutterwave")
                                .description("Flutterwave")
                                .additionalProcessingFeeFlag(false)
                                .processingFeePercentage(new BigDecimal(3))
                                .processingFeeFlatRateAmount(new BigDecimal(0))
                                .callBackUrl("http://localhost:9996/app/pay/callback-payment.srf")
                                .switchTransactionResponseFieldName("trxref")
                                .processingFeeMaximumCap(new BigDecimal(999999999999999l))
                                .appFilePath(appFilePath)
                                //test payment processor url
                                .paymentProcessorUrl("http://flw-pms-dev.eu-west-1.elasticbeanstalk.com/flwv3-pug/getpaidx/api/verify")
                                .build(),

                        null);

        Assert.assertNotNull(saveNew);


        Optional<Currency> currency
                = currencyService.findByID(AppConstant.Currency.NAIRA);

        if(currency.isPresent()){

            LOGGER.debug("found currency will now begin saving payment as a dollar processor");

            PaymentMethodSupportedCurrency supportedCurrency =
                    paymentMethodSupportedCurrencyService.saveNew(PaymentMethodSupportedCurrency
                                    .builder().status(AppConstant.NEW_ENTITY)
                                    .paymentMethod(saveNew).currency(currency.get()).build()
                            , null);

            Assert.assertNotNull(supportedCurrency);

        }

    }


    @Test
    public void test_createInternationalCardProcessor(){

        LOGGER.debug("about to create one international bank card processor");

        //first create the file path
        AppFilePath appFilePath =
                appFilePathService.saveNew(AppFilePath.builder()
                        .fileName("access-bank-logo")
                        .fileType("png")
                        .status(AppConstant.NEW_ENTITY)
                        .build(), null);

        Assert.assertNotNull(appFilePath);

       PaymentMethod saveNew = paymentMethodService
                .saveNew(PaymentMethod.builder()
                        .status(AppConstant.NEW_ENTITY)
                        .name("RavePay")
                        .description("RavePay by Access bank")
                        .additionalProcessingFeeFlag(false)
                        .processingFeePercentage(new BigDecimal(3))
                        .processingFeeFlatRateAmount(new BigDecimal(0))
                        .callBackUrl("http://localhost:9996/app/pay/callback-payment.srf")
                        .switchTransactionResponseFieldName("trxref")
                        .processingFeeMaximumCap(new BigDecimal(999999999999999l))
                        .appFilePath(appFilePath)
                        //test payment processor url
                        .paymentProcessorUrl("http://flw-pms-dev.eu-west-1.elasticbeanstalk.com/flwv3-pug/getpaidx/api/verify")
                        .build(),

                null);

        Assert.assertNotNull(saveNew);


        Optional<Currency> currency
                = currencyService.findByID(AppConstant.Currency.DOLLARS);

        if(currency.isPresent()){

            LOGGER.debug("found currency will now begin saving payment as a dollar processor");

            PaymentMethodSupportedCurrency supportedCurrency =
                    paymentMethodSupportedCurrencyService.saveNew(PaymentMethodSupportedCurrency
                    .builder().status(AppConstant.NEW_ENTITY)
                    .paymentMethod(saveNew).currency(currency.get()).build()
            , null);

            Assert.assertNotNull(supportedCurrency);

        }


    }
}
