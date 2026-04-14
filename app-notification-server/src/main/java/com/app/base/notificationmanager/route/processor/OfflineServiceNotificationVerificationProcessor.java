package com.app.base.notificationmanager.route.processor;

import com.cwg.billsnpay.domain.BillerAdmin;
import com.cwg.billsnpay.domain.OfflineServiceNotificationJob;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.service.XGenericMailDto;
import com.cwg.billsnpay.service.gen.OfflineServiceNotificationJobService;
import com.cwg.billsnpay.service.main.XBillerAdminService;
import com.cwg.billsnpay.service.main.XBillerServiceService;
import com.cwg.billsnpay.service.main.XNotificationService;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 11/17/17 11:32 AM
 * -------------------------------------------------------------
 */
@Component
public class OfflineServiceNotificationVerificationProcessor implements Processor {

    private static Logger LOGGER = LoggerFactory.getLogger(OfflineServiceNotificationVerificationProcessor.class);

    @Inject
    private XBillerServiceService xBillerServiceService;

    @Inject
    private XBillerAdminService xBillerAdminService;

    @Inject
    private XNotificationService xNotificationService;


    @Inject
    private OfflineServiceNotificationJobService offlineServiceNotificationJobService;

    public static final String HEADER_VALID_NOTIFICATION = "service.valid.notification";

    @Override
    public void process(Exchange exchange) throws Exception {

        LOGGER.debug("about to verify notification status and convert to notification if still offline");

        OfflineServiceNotificationJob offlineServiceNotificationJob =
                exchange.getIn().getBody(OfflineServiceNotificationJob.class);

        LOGGER.debug("verify current service status");

        boolean serviceOnline = false;
        String failureReason = "";

        try{

            LOGGER.debug("check if service is available currently");
            serviceOnline =
                    xBillerServiceService.getServiceStatus(offlineServiceNotificationJob.getService());



        }catch (Exception e){

            LOGGER.error(e.getMessage());
            failureReason = e.getMessage();
        }


        if(!serviceOnline){
            LOGGER.debug("service is still offline");

            exchange.getOut().setHeader(HEADER_VALID_NOTIFICATION, true);

            //convert to a message and send
            ArrayList<XGenericMailDto> mails  = new ArrayList<>();

            List<BillerAdmin> foundAdmins =
                    xBillerAdminService.getBillerAdmins(offlineServiceNotificationJob.getService().getBill().getBiller());

            //add the default user as a biler admin
            foundAdmins.add(BillerAdmin.builder()
                    .appUser(offlineServiceNotificationJob.getService().getBill().getBiller().getAppUser())
                    .build());

            for(BillerAdmin billerAdmin : foundAdmins){


                List<String> mailRecipient = new ArrayList<>();
                mailRecipient.add(billerAdmin.getAppUser().getEmail());


                //hardcoded email notification
                Map<String, Object> extraObject = new HashMap<>();
                extraObject.put("firstName",billerAdmin.getAppUser().getAppUserDetail().getFirstName());
                extraObject.put("failureReason", "Reason:  " + failureReason);
                extraObject.put("serviceName", offlineServiceNotificationJob.getService().getName());

                AppConstant.NotificationTemplateType notificationTypeTemplate =
                        AppConstant.NotificationTemplateType.SERVICE_OFFLINE_NOTIFICATION;


                XGenericMailDto xGenericMailDto = XGenericMailDto.builder()
                        .messageId("ebpp")
                        .countryId("")
                        .emailBody("Dear Customer, ")
                        .emailSubject("Settlement Report")
                        .emailRecipients(mailRecipient)
                        .extraObject(extraObject)
                        .notificationTemplateType(notificationTypeTemplate)
                        .build();

                mails.add(xGenericMailDto);

            }


            LOGGER.debug("about to send mail notification");
            xNotificationService.sendMail(mails);




        }else{
            //remove tracker
            exchange.getOut().setHeader(HEADER_VALID_NOTIFICATION, false);
            //tracker no longer valid as service is back online
            LOGGER.debug("about deleting job");
            offlineServiceNotificationJobService.delete(offlineServiceNotificationJob);
            LOGGER.debug("finished deleting job");
        }

    }
}
