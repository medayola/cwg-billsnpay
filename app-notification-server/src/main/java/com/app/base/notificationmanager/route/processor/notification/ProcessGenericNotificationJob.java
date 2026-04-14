package com.app.base.notificationmanager.route.processor.notification;

import com.app.base.notificationmanager.dto.GenericMailDto;
import com.app.base.notificationmanager.dto.GenericSmsDto;
import com.app.base.notificationmanager.exception.InvalidNotificationJobException;
import com.cwg.billsnpay.domain.AppUserDetail;
import com.cwg.billsnpay.domain.BillTransaction;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.domain.SentNotificationDto;
import com.cwg.billsnpay.dto.service.GenericNotificationDto;
import com.cwg.billsnpay.service.gen.BillTransactionService;
import com.cwg.billsnpay.service.main.XDocumentGeneratorService;
import com.cwg.billsnpay.service.main.XUserService;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 11 25,2016 7:23 AM
 */
@Component
public class ProcessGenericNotificationJob implements Processor {

    private static Logger LOGGER = LoggerFactory.getLogger(ProcessGenericNotificationJob.class);

    @Autowired
    private XUserService xUserService;

    @Autowired
    private BillTransactionService billTransactionService;

    @Autowired
    private XDocumentGeneratorService xDocumentGeneratorService;

    @Value("${receipt.file.download.path}")
    private String receiptFileDownloadPath;

    public static String HEADER_NOTIFICATION_TYPE = "header.notification.type";
    public static String HEADER_HAS_SMS_LOAD = "header.has.sms.load";
    public static String HEADER_HAS_EMAIL_LOAD = "header.has.email.load";
    public static String HEADER_SMS_PAYLOAD = "sms.payload";
    public static String HEADER_EMAIL_PAYLOAD = "email.payload";

    @Override
    public void process(Exchange exchange) throws Exception {

        GenericNotificationDto job =
                exchange.getIn().getBody(GenericNotificationDto.class);

        LOGGER.debug("about to process the following job {} ", job);

        //first check what kind of job it is
        Optional<AppUserDetail> appUserDetailOptional = xUserService.findByUserId(job.getRecipientUserId());

        LOGGER.debug("after finding the user b user id ");

        BillTransaction billTransaction = null;

        //get the transaction id if there was a transaction attached to it
        if(job.getNotificationJobDto().getBillTransactionId() != null){

            LOGGER.debug("getting the bill transaction from the database, since a non ull value was passed {} ",

                    job.getNotificationJobDto().getBillTransactionId());


            Optional<BillTransaction> billTransactionOptional =
                    billTransactionService.findByID(job.getNotificationJobDto().getBillTransactionId());

            if(!billTransactionOptional.isPresent()){
                LOGGER.debug("original bill transaction was not found for id {} ",
                        job.getNotificationJobDto().getBillTransactionId());
            }
            billTransaction = billTransactionOptional.get();

            LOGGER.debug("found the bill transaction {} ", billTransaction);
        }

        LOGGER.debug("setting the notification type header for the notification job");
        exchange.getIn().setHeader(HEADER_NOTIFICATION_TYPE,
                job.getNotificationJobDto().getNotificationTypeId());


        String email = appUserDetailOptional.get().getAppUser().getEmail();
        String phoneNumber = appUserDetailOptional.get().getPhoneNumber();


        //build the options
        Map<String, Object> map = new HashMap<>();
        if(job.getToken() != null) map.put("token", job.getToken());
        map.put("firstName", appUserDetailOptional.get().getFirstName());
        map.put("lastName", appUserDetailOptional.get().getLastName());

        List<String> emailReciepientList = new ArrayList<>();
        emailReciepientList.add(email);

        LOGGER.debug("after setting the header notification type");
        //check what type of message was called
        if(job.getNotificationJobDto().getNotificationTypeId()
                .equals(AppConstant.NotificationType.SYSTEM_NEW_CONSUMER)){

            //email pay load required for type new user
            exchange.getIn().setHeader(HEADER_HAS_EMAIL_LOAD, true);

            if(email == null){
                throw new InvalidNotificationJobException("can not send email, no email provided");
            }

            String subject = "Welcome to Billsnpay";

            GenericMailDto genericMailDto = GenericMailDto.builder()
                    .emailSubject(subject)
                    .extraObject(map)
                    .emailRecipients(emailReciepientList)
                    .notificationTemplateType(AppConstant.NotificationTemplateType.ACCOUNT_ACTIVATION)
                    .build();

            //add the email payload
            exchange.getIn().setHeader(HEADER_EMAIL_PAYLOAD, genericMailDto);

        }
        //check if it is a new bill alert
        else if(job.getNotificationJobDto().getNotificationTypeId()
                .equals(AppConstant.NotificationType.SYSTEM_NEW_BILL)){

            //email pay load required for type new user
            exchange.getIn().setHeader(HEADER_HAS_EMAIL_LOAD, true);
            exchange.getIn().setHeader(HEADER_HAS_SMS_LOAD, true);

            if(email == null){
                throw new InvalidNotificationJobException("can not send email, no email provided");
            }

            if(billTransaction != null){

                map.put("billRef", billTransaction.getBillReference());
                map.put("billerName", billTransaction.getBill().getBiller().getName());
                map.put("billName", billTransaction.getBillName());
                map.put("verified", billTransaction.getBill().getBiller().isVerified());

                if(billTransaction.getBill().getInvoiceTemplate() != null){

                    try{
                        LOGGER.debug("about to generate invoice for the receipt");

                        String fileName =
                                xDocumentGeneratorService
                                        .generateInvoice(receiptFileDownloadPath, billTransaction.getId());

                        LOGGER.debug("finished generating the invoice");
                        map.put("invoice", fileName);


                    }catch (Exception e){

                        LOGGER.error(e.getMessage());
                        e.printStackTrace();
                    }

                }

            }

            String subject = "New Bill Notification";


            SentNotificationDto sentNotificationDto =
                    SentNotificationDto.builder()
                            .recipientAddress(email)
                            .notificationPurpose(subject)
                            .messageType(AppConstant.SentNotificationConstants.NOTIFICATION_TYPE_EMAIL)
                            .billerId(billTransaction.getBill().getBiller().getId())
                            .build();

            GenericMailDto genericMailDto = GenericMailDto.builder()
                    .emailSubject(subject)
                    .extraObject(map)
                    .sentNotificationDto(sentNotificationDto)
                    .emailRecipients(emailReciepientList)
                    .notificationTemplateType(AppConstant.NotificationTemplateType.BILL_NEW)
                    .build();

            //add the email payload
            exchange.getIn().setHeader(HEADER_EMAIL_PAYLOAD, genericMailDto);


            LOGGER.debug("set the sms payload");

            List<String> recipientList = new ArrayList<>();
            recipientList.add(phoneNumber);

            String message = " just added a new bill to your account, " +
                            "please go to www.billsnpay.com/quickpay.srf?billRef=" + billTransaction.getBillReference() +" to view this bill and pay ";

            if(billTransaction != null ){

                message = billTransaction.getBill().getBiller().getName() + message;
            }

            GenericSmsDto smsDto = new GenericSmsDto();
            smsDto.setMessage(message);
            smsDto.setMessageRecipientNo(recipientList);
            smsDto.setMessageId(billTransaction.getBill().getBiller().getSenderId());
            //set the new message as the body
            exchange.getIn().setBody(smsDto);

            LOGGER.debug("sms about to send is {} ", smsDto);

            exchange.getIn().setHeader(HEADER_SMS_PAYLOAD, smsDto);

        }

    }
}
