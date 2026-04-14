package com.app.base.notificationmanager.route.processor;

import com.cwg.billsnpay.domain.DonationTemp;
import com.cwg.billsnpay.domain.ServiceTemp;
import com.cwg.billsnpay.domain.SwitchBillPayment;
import com.cwg.billsnpay.domain.SwitchPaymentResponseTrackJob;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.domain.SwitchBillPaymentDto;
import com.cwg.billsnpay.dto.domain.SwitchPaymentResponseTrackJobDto;
import com.cwg.billsnpay.dto.service.PaymentReceiptDto;
import com.cwg.billsnpay.service.gen.DonationTempService;
import com.cwg.billsnpay.service.gen.ServiceTempService;
import com.cwg.billsnpay.service.gen.SwitchBillPaymentService;
import com.cwg.billsnpay.service.gen.SwitchPaymentResponseTrackJobService;
import com.cwg.billsnpay.service.main.XPaymentService;
import com.cwg.billsnpay.service.main.XUserService;
import com.cwg.billsnpay.web.retrofit.client.FlutterwaveService;
import com.cwg.billsnpay.web.retrofit.client.InterswitchService;
import com.cwg.billsnpay.web.retrofit.client.NibssService;
import com.cwg.billsnpay.web.retrofit.client.dto.FlutterwaveRequeryV2Response;
import com.cwg.billsnpay.web.retrofit.client.dto.InterSwitchGetTranStatusResponse;
import com.cwg.billsnpay.web.retrofit.client.dto.NibbsRequeryTranResponse;
import com.google.gson.Gson;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.inject.Inject;
import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 6/13/17 9:53 AM
 */
@Component
public class PaymentTrackerProcessor implements Processor{

    private static Logger LOGGER = LoggerFactory.getLogger(PaymentTrackerProcessor.class);

    @Inject
    private SwitchPaymentResponseTrackJobService switchPaymentResponseTrackJobService;

    @Inject
    private NibssService nibssService;

    @Inject
    private XUserService xUserService;

    @Inject
    private ServiceTempService serviceTempService;

    @Inject
    private DonationTempService donationTempService;

    @Inject
    private XPaymentService xPaymentService;

    @Inject
    private InterswitchService interswitchService;

    @Inject
    private SwitchBillPaymentService switchBillPaymentService;


    @Value("${interswitch.product.code}")
    private String interswitchProductCode;


    @Value("${interswitch.interswitch.mac.key}")
    private String interswitchMacKey;

    @Inject
    private FlutterwaveService flutterwaveService;

    public static String HEADER_TRAN_OK = "header.tran.ok";

    private void processSuccessfulTran(SwitchBillPayment switchBillPayment, SwitchPaymentResponseTrackJob switchPaymentResponseTrackJob){

        LOGGER.debug("response was successful but no receipt was sent");
        LOGGER.debug("will begin fix for transaction");


        SwitchBillPaymentDto dto = switchBillPaymentService.entity2DTO(switchBillPayment);


        Optional<ServiceTemp> foundTemp = serviceTempService.getRepository()
                .findOneUnpaidByTransaction(switchBillPayment.getSwitchTransactionId());

        if(foundTemp.isPresent()){
            LOGGER.debug("bill was a service");

            //update the service to paid here
            PaymentReceiptDto receiptDto = xPaymentService
                    .processAndSaveSuccessfulSwitchResponse(dto,
                            switchBillPayment.getOriginalAmount(),
                            foundTemp.get(), xUserService.getSystemAsCurrentLoggedInUser());

            LOGGER.debug("payment receipt sent {} ", receiptDto);

        }else{

            Optional<DonationTemp> foundDonationTemp =
                    donationTempService.getRepository()
                            .findOneUnpaidDonationTempByTransaction(switchBillPayment.getSwitchTransactionId());

            if(foundDonationTemp.isPresent()){


                //update the donation temp here
                PaymentReceiptDto receiptDto =  xPaymentService
                        .processAndSaveSuccessfulSwitchResponse(dto,
                                switchBillPayment.getOriginalAmount(),
                                foundDonationTemp.get(),
                                xUserService.getSystemAsCurrentLoggedInUser());

                LOGGER.debug("payment receipt sent {} ", receiptDto);

            }else{

                LOGGER.debug("this has to be a bill so will update it as a bill");

                PaymentReceiptDto receiptDto = xPaymentService.processAndSaveSuccessfulSwitchResponse(dto,
                        switchBillPayment.getOriginalAmount(),null, false,xUserService.getSystemAsCurrentLoggedInUser());

                LOGGER.debug("payment receipt sent {} ", receiptDto);

            }
        }

        //first delete the trigger
        switchPaymentResponseTrackJobService.delete(switchPaymentResponseTrackJob);

    }

    private void processTrackerNoResponse(SwitchPaymentResponseTrackJob switchPaymentResponseTrackJob) throws Exception{

        LOGGER.debug("no response will try again later");
        //update trigger time
        //check again in 5 minutes
        switchPaymentResponseTrackJob.setTriggerTime(switchPaymentResponseTrackJob.getTriggerTime().plusMinutes(5));
        switchPaymentResponseTrackJob.setStatus(AppConstant.NEW_ENTITY);

        switchPaymentResponseTrackJobService.saveUpdate(switchPaymentResponseTrackJob,
                xUserService.getSystemAsCurrentLoggedInUser());
        LOGGER.debug("finished updating trigger will try again later");
    }

    private void processTrackerOtherResponse(SwitchPaymentResponseTrackJob switchPaymentResponseTrackJob) throws Exception{

        switchPaymentResponseTrackJob.setTriggerTime(switchPaymentResponseTrackJob.getTriggerTime().plusMinutes(5));
        switchPaymentResponseTrackJob.setStatus(AppConstant.NEW_ENTITY);

        if(switchPaymentResponseTrackJob.getRetryCount() >= 2){

            LOGGER.debug("end of trigger life");
            switchPaymentResponseTrackJobService.delete(switchPaymentResponseTrackJob);

        }else{
            switchPaymentResponseTrackJob.setRetryCount(switchPaymentResponseTrackJob.getRetryCount() + 1);
            switchPaymentResponseTrackJobService.saveUpdate(switchPaymentResponseTrackJob,
                    xUserService.getSystemAsCurrentLoggedInUser());
            LOGGER.debug("finished processing the trigger");

        }
    }


    @Override
    public void process(Exchange exchange) throws Exception {

        LOGGER.debug("about to process");

        LOGGER.debug("updating the found track job dto to P");
        SwitchPaymentResponseTrackJobDto
                trackJobDto = exchange.getIn()
                .getBody(SwitchPaymentResponseTrackJobDto.class);

        Optional<SwitchPaymentResponseTrackJob> found =
                switchPaymentResponseTrackJobService.findByID(trackJobDto.getId());

        if(found.isPresent()){
            //check if the switch bill has already been marked as paid
            //i.e if it is still the first version that means it hasn't been updated yet
            if(found.get().getSwitchBillPayment().getVersion() > 0 &&
                    !StringUtils.isEmpty(found.get().getSwitchBillPayment().getSwitchResponse())){
                LOGGER.debug("payment was completed successfully");
                exchange.getIn().setHeader(HEADER_TRAN_OK, true);
                LOGGER.debug("deleting the tracker as it has outlived its usefulness");
                switchPaymentResponseTrackJobService.delete(found.get());
                return;
            }


            //transaction was unsuccessful, will begin validation
             SwitchBillPayment switchBillPayment =
                     found.get().getSwitchBillPayment();


            if("nibss".equalsIgnoreCase(switchBillPayment.getRequestSwitch())){

                LOGGER.debug("nibss request not validated here");
                NibbsRequeryTranResponse response =
                        nibssService.requerTran(switchBillPayment.getSwitchTransactionId());

                if(response.getResponseCode().equals("000")){


                    processSuccessfulTran(switchBillPayment, found.get());


                    //no response api seems to be offline
                }else if(response.getResponseCode().equals(NibssService.ERROR_NO_RESPONSE)){

                    //process tracker no response
                    processTrackerNoResponse(found.get());

                }else{

                    //process tracker other response
                    processTrackerOtherResponse(found.get());
                }

                //check if it is interswitch
            }else if("interswitch".equalsIgnoreCase(switchBillPayment.getRequestSwitch())){


                if(switchBillPayment.getOriginalAmount() != null){

                    String strippedAmount = switchBillPayment.getOriginalAmount().replace(".", "");


                    try{

                        InterSwitchGetTranStatusResponse interSwitchGetTranStatusResponse =
                                interswitchService
                                        .getInterswitchTranStatus(interswitchProductCode,
                                                switchBillPayment.getSwitchTransactionId(),
                                                strippedAmount,
                                                computeHash(interswitchProductCode + switchBillPayment.getSwitchTransactionId()
                                                        + interswitchMacKey));

                        if(interSwitchGetTranStatusResponse.getResponseCode().equalsIgnoreCase("00")){

                            processSuccessfulTran(switchBillPayment, found.get());


                        }else if(interSwitchGetTranStatusResponse.getResponseCode()
                                .equals(InterswitchService.ERROR_NO_RESPONSE)){

                            //process tracker no response
                            processTrackerNoResponse(found.get());

                        }else {

                            processTrackerOtherResponse(found.get());
                        }
                    }catch (Exception e){

                        LOGGER.error(e.getMessage());
                        processTrackerNoResponse(found.get());
                    }




                }



            }
            //add flutterwave
            else if("ravepay".equalsIgnoreCase(switchBillPayment.getRequestSwitch()) ||
                    "flutterwave".equalsIgnoreCase(switchBillPayment.getRequestSwitch())){

                LOGGER.debug("performing flutter wave requery activated for tracker");
                try{

                    FlutterwaveRequeryV2Response requeryResponse  =
                            flutterwaveService.requeryTransaction(switchBillPayment.getSwitchTransactionId());

                    LOGGER.debug("response gotten was {} ", new Gson().toJson(requeryResponse));

                    if(requeryResponse.getData() !=null &&
                            ("00".equalsIgnoreCase(requeryResponse.getData().getChargecode()) ||
                                    "0".equalsIgnoreCase(requeryResponse.getData().getChargecode()))

                            &&

                            switchBillPayment.getSwitchTransactionId()
                                    .equalsIgnoreCase(requeryResponse.getData().getTxref())

                            && "successful".equalsIgnoreCase(requeryResponse.getData().getStatus())){

                        LOGGER.debug("verified payment successful");
                        processSuccessfulTran(switchBillPayment, found.get());

                    } else if(requeryResponse.getData() == null ||
                            InterswitchService.ERROR_NO_RESPONSE
                                    .equalsIgnoreCase(requeryResponse.getData().getChargecode())){

                        //process tracker no response
                        processTrackerNoResponse(found.get());

                    }else {

                        processTrackerOtherResponse(found.get());
                    }


                }catch (Exception e){

                    LOGGER.error(e.getMessage());
                    processTrackerNoResponse(found.get());
                }


            }else{
                //send a mail since we cant verify this guy
                //unsupported operation
                switchPaymentResponseTrackJobService.delete(found.get());
            }

        }

    }

    public String computeHash(String stringToHash) {
        String generatedPassword = null;
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-512");
//			md.update(salt.getBytes("UTF-8"));
            byte[] bytes = md.digest(stringToHash.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < bytes.length; i++) {
                sb.append(Integer.toString((bytes[i] & 0xff) + 0x100, 16).substring(1));
            }
            generatedPassword = sb.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return generatedPassword.toUpperCase();
    }


}
