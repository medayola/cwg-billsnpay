package com.app.base.notificationmanager.route.processor.notification;

import com.cwg.billsnpay.domain.BillTransaction;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.service.gen.BillTransactionService;
import com.cwg.billsnpay.service.main.XBillTransactionService;
import com.cwg.billsnpay.service.main.XNotificationService;
import com.cwg.billsnpay.service.main.XTransactionTrackService;
import com.cwg.billsnpay.service.main.XUserService;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 01 16,2017 6:11 PM
 * this component is used only as a fix for when notifications where not created
 * automaticaly on transaction creation
 */
@Component
public class CreateNotificationFixProcessor implements Processor {

    private static Logger LOGGER = LoggerFactory.getLogger(CreateNotificationFixProcessor.class);

    @Autowired
    private XNotificationService xNotificationService;

    @Autowired
    private XUserService xUserService;

    @Autowired
    private BillTransactionService billTransactionService;

    @Autowired
    private XBillTransactionService xBillTransactionService;


    @Autowired
    private XTransactionTrackService xTransactionTrackService;


    @Override
    public void process(Exchange exchange) throws Exception {

        String args = exchange.getIn().getBody(String.class);


        String[] argArray = args.split(":");

        String mode = argArray[0];

        LOGGER.debug("this is the mode {} ", mode);

        if(mode.equals("fix-notifications")){

            fixNotifications();

        }else if(mode.equals("resend-user-emails")){

            resendUserCreationEmails();

        }else if(mode.equals("create-def-templates")){

            createDefTemplates();
        }else if(mode.equalsIgnoreCase("create-tracker")){

            if(argArray.length > 1){
                LOGGER.debug("about to create new tracker for switch transaction {} ", argArray[1]);

                xTransactionTrackService
                        .createSwitchPaymentTracker(argArray[1]);

                LOGGER.debug("finished creating custom payment tracker");

            }
        }

    }


    //this template is going to be created and assigned to all currently available bills
    //will depreciate this later
    private void createDefTemplates(){



    }

    private void resendUserCreationEmails(){

        LOGGER.debug("about to resend activation emails");


        xBillTransactionService.resendUserActivationEmails();
    }

    private void fixNotifications(){

        //first get all unpaid bill transactions in the system
        LOGGER.debug("finding all bill transactions that are unpaid from the system");

        try{

            Optional<List<BillTransaction>> billTransactionList =
                    billTransactionService.getRepository()
                            .findAllBillTransactionByStatus(AppConstant.PaymentStatus.NOT_PAID);


            if(billTransactionList.isPresent()){

                LOGGER.debug("looping thru all the transactions to create the notification record if exists");

                for(BillTransaction billTransaction : billTransactionList.get()){

                    LOGGER.debug("attempting to create bill transaction for the following bill transaction " +
                            " {} " , billTransaction.getId());

                    xNotificationService.createBillTransactionNotification(billTransaction,
                            xUserService.getSystemAsCurrentLoggedInUser(), false);
                }
            }
        }catch (Exception e){

            e.printStackTrace();
            LOGGER.error(e.getMessage());
        }
    }
}
