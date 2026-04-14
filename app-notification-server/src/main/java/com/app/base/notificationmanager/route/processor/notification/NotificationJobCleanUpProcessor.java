package com.app.base.notificationmanager.route.processor.notification;

import com.cwg.billsnpay.domain.BillTransaction;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.repository.BillTransactionRepository;
import com.cwg.billsnpay.service.main.XNotificationService;
import com.cwg.billsnpay.service.main.XUserService;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 01 20,2017 7:43 PM
 * this will clean up the notifications which for any reason dont get queued up in the notification server
 * this will run once a day at a predefined time
 */

@Component
public class NotificationJobCleanUpProcessor implements Processor {

    private static Logger LOGGER =
            LoggerFactory.getLogger(NotificationJobCleanUpProcessor.class);

    @Inject
    private XNotificationService xNotificationService;

    @Inject
    private XUserService xUserService;

    @Inject
    private BillTransactionRepository billTransactionRepository;

    @Override
    public void process(Exchange exchange) throws Exception {
        LOGGER.debug("running jobs to clean up system notifications that have not been set");

        List<BillTransaction> transactionsWithoutReminders = new ArrayList<>();
        //get all paid bills in batches to prevent clogging system
        int pageNumber = 0;
        int numberPerPage = 5;

        //going in a loop to be more efficient and load in pages

        while(true){

            Pageable pageable = new PageRequest(pageNumber,numberPerPage);


            Page<BillTransaction> page =
                    billTransactionRepository
                            .findBillTransactionsWithoutScheduledNotifications(pageable,
                                    AppConstant.PaymentStatus.NOT_PAID);

            LOGGER.debug("total records found are {} ",page.getTotalElements());


            //create notifications for them
            for(BillTransaction billTransaction : page.getContent()){

                try{


                    LOGGER.debug("about to create bill transaction record for {} ",
                            billTransaction.getId());

                    //check all the notifications the bills supports
                    xNotificationService.createBillTransactionNotification(billTransaction,
                            xUserService.getSystemAsCurrentLoggedInUser(), false );


                }catch (Exception e){

                    LOGGER.error("failed fixing the notification creator for this transaction {} ",
                            billTransaction.getId());
                    LOGGER.error(e.getMessage());
                }


            }

            if(!page.hasNext()){

                LOGGER.debug("this is the last page, breaking here");
                break;
            }

            pageNumber ++;
        }

    }
}
