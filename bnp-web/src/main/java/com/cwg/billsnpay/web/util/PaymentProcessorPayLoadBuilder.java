package com.cwg.billsnpay.web.util;

import com.cwg.billsnpay.web.controller.vm.FormField;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Author Josiah Adetayo
 * @Email j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created November 11/21/2016 8:32 PM
 */
@Component
public class PaymentProcessorPayLoadBuilder {

    private static Logger LOGGER = LoggerFactory.getLogger(PaymentProcessorPayLoadBuilder.class);

    @Value("${interswitch.interswitch.mac.key}")
    private String mackey;

    @Value("${nibss.client.id}")
    private String nibssClientId;

    @Value("${nibss.client.secret}")
    private String nibssClientSecret;

    @Value("${rave.pay.client.secret}")
    private String ravePaySecretKey;

    @Value("${rave.pay.client.public.key}")
    private String ravePayPublicKey;

    public Map<String, Object> buildPayLoad(final AbstractPayloadDto abstractPayloadDto){
        Map<String, Object> params = new HashMap<>();

        //This is a temporary measure, but has to be implemented due to fatigue (Strategy pattern might be used)
        if(abstractPayloadDto.getPaymentProcessorType().equalsIgnoreCase("Interswitch")){
//            String test_mackey = "D3D1D05AFE42AD50818167EAC73C109168A0F108F32645C8B59E897FA930DA44F9230910DAC9E20641823799A107A02068F7BC0F4CC41D2952E249552255710F";
//            String live_mackey = "C6836DBCED52B1D18EF86FC7F7277B2CF0A859046A38D5866501CB06A82F1E4BB58AC13CF24D7C17F176BED8FCF392F81168630EFC0536C297EE2F9EFE2A3C6C";
//            String mackey = live_mackey;
//            String mackey = test_mackey;

            String unHashed = new StringBuilder(abstractPayloadDto.getTransactionId())
                    .append(abstractPayloadDto.getProductId())
                    .append("101")
                    .append(convertToKobo(abstractPayloadDto.getAmount()))
                    .append(abstractPayloadDto.getCallbackURL())
                    .append(mackey)
                    .toString();

            String hash = MessageDigestGenerator.computeHash(unHashed);

            LOGGER.info("Unhashed::: {}",unHashed);
            LOGGER.info("Hashed::: {}", hash);

            // Build the key value parameters
            params.put("product_id",abstractPayloadDto.getProductId());
            params.put("amount",convertToKobo(abstractPayloadDto.getAmount()));
            params.put("currency",abstractPayloadDto.getCurrencyCode());
            params.put("cust_id",abstractPayloadDto.getPayerName());
            params.put("txn_ref",abstractPayloadDto.getTransactionId());
            params.put("pay_item_id","101");
            params.put("merchant_name","Computer Warehouse Group Plc");
            params.put("web_site","www.billsnpay.com");
            params.put("site_redirect_url",abstractPayloadDto.getCallbackURL());
            params.put("hash",hash);

        }else if(abstractPayloadDto.getPaymentProcessorType().equalsIgnoreCase("RavePay") ||
                abstractPayloadDto.getPaymentProcessorType().equalsIgnoreCase("Flutterwave")  ){

            if(StringUtils.isEmpty(abstractPayloadDto.getPayerEmail())){

                abstractPayloadDto.setPayerEmail("info@billsnpay.com");
            }

            params.put("customer_email", abstractPayloadDto.getPayerEmail());
            params.put("amount", abstractPayloadDto.getAmount().doubleValue());
            params.put("currency",abstractPayloadDto.getCurrency3LetterShortCode());
            params.put("custom_logo","https://www.billsnpay.com/resources/img/billsnpay.png");
            params.put("custom_description","");
            params.put("custom_title","BillsNPay");
            params.put("processor_type","ravepay");
            params.put("json_response", "");
            params.put("txref", abstractPayloadDto.getTransactionId());
            params.put("PBFPubKey", ravePayPublicKey);
           // params.put("secKey", ravePaySecretKey);
            params.put("returnURL", abstractPayloadDto.getCallbackURL());

        }
        else if(abstractPayloadDto.getPaymentProcessorType().equalsIgnoreCase("Remita")){

            // Build the key value parameters
            params.put("payerName", abstractPayloadDto.getPayerName());
            params.put("payerEmail", abstractPayloadDto.getPayerEmail());
            params.put("payerPhone", abstractPayloadDto.getPayerPhone());
            params.put("amt", abstractPayloadDto.getAmount().doubleValue());
            params.put("paymentType", abstractPayloadDto.getPaymentType());
            params.put("transactionId", abstractPayloadDto.getTransactionId());
            params.put("appName", "PERMIT");
            params.put("returnURL", abstractPayloadDto.getCallbackURL());

        }
        else if(abstractPayloadDto.getPaymentProcessorType().equalsIgnoreCase("gtpay")){

            //TODO : implementation will be decided later
        }else if(abstractPayloadDto.getPaymentProcessorType().equalsIgnoreCase("NIBSS")){

            String hash = MessageDigestGenerator.computeHash(
                    new StringBuilder(nibssClientId)
                            .append(abstractPayloadDto.getProductId())
                            .append(abstractPayloadDto.getPayerName()) // Product Description
                            .append(convertToKobo(abstractPayloadDto.getAmount()))
                            .append(abstractPayloadDto.getCurrencyCode())
                            .append(abstractPayloadDto.getTransactionId())
                            .append(abstractPayloadDto.getCallbackURL())
                            .append(nibssClientSecret)
                            .toString());

            // Build the key value parameters
            params.put("clientId", nibssClientId);
            params.put("productId", abstractPayloadDto.getProductId());
            params.put("productDescription", abstractPayloadDto.getPayerName());
            params.put("amount", convertToKobo(abstractPayloadDto.getAmount()));
            params.put("currency", abstractPayloadDto.getCurrencyCode());
            params.put("transactionId", abstractPayloadDto.getTransactionId());
            params.put("clientHash", hash);
            params.put("returnURL", abstractPayloadDto.getCallbackURL());

            LOGGER.info("Generated Hash Value: {}",hash);

        }else if(abstractPayloadDto.getPaymentProcessorType().equalsIgnoreCase("Bank")){
            // TODO -- Implementation will be decided later
        }

        return params;
    }
    public List<FormField> buildFormFieldPayLoad(final AbstractPayloadDto abstractPayloadDto){
        // Declare the container for the FormFields to be built
       List<FormField> formFields = new ArrayList<>();

       Map<String, Object> params = buildPayLoad(abstractPayloadDto);

       LOGGER.debug("built params {} ", params);

       for(String key : params.keySet()) {
           formFields.add(FormField.builder()
                   .name(key)
                   .value(params.get(key).toString())
                   .type("hidden")
                   .build());
       }
        return formFields;
    }

    private String convertToKobo(BigDecimal amount) {

        //TODO: Josiah u need to be audited
        DecimalFormat decimalFormat = new DecimalFormat("#");
        LOGGER.debug("converted amount {}" , decimalFormat.format(amount.multiply(new BigDecimal(100))));
        return decimalFormat.format(amount.multiply(new BigDecimal(100)));
    }



}
