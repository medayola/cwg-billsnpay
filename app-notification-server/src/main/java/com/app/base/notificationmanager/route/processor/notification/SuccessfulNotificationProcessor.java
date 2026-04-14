package com.app.base.notificationmanager.route.processor.notification;

import com.cwg.billsnpay.domain.BillTransaction;
import com.cwg.billsnpay.domain.NotificationHistory;
import com.cwg.billsnpay.domain.NotificationJob;
import com.cwg.billsnpay.domain.NotificationType;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.domain.NotificationJobDto;
import com.cwg.billsnpay.service.gen.BillTransactionService;
import com.cwg.billsnpay.service.gen.NotificationHistoryService;
import com.cwg.billsnpay.service.gen.NotificationJobService;
import com.cwg.billsnpay.service.gen.NotificationTypeService;
import com.cwg.billsnpay.service.main.XUserService;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.inject.Inject;
import java.time.ZonedDateTime;
import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 11 23,2016 12:01 PM
 */

@Component
public class SuccessfulNotificationProcessor implements Processor{

    private static Logger LOGGER = LoggerFactory.getLogger(SuccessfulNotificationProcessor.class);

    @Autowired
    private NotificationHistoryService notificationHistoryService;

    @Autowired
    private NotificationJobService notificationJobService;

    @Autowired
    private XUserService xUserService;

    @Inject
    public BillTransactionService billTransactionService;

    @Inject
    public NotificationTypeService notificationTypeService;
    @Override
    public void process(Exchange exchange) throws Exception {

        NotificationJobDto originalNotificationJob = (NotificationJobDto) exchange.getIn()
                .getHeader(ReminderNotificationProcessor.HEADER_ORIGINAL_NOTIFICATION_OBJECT);

        LOGGER.debug("about to get the original notification job from the header {} ",
                originalNotificationJob);

        LOGGER.debug("find formal notification job and delete");

        Optional<NotificationJob> previous
                        = notificationJobService.findByID(originalNotificationJob.getId());

        LOGGER.debug("about deleting previous job");
        notificationJobService.getRepository().delete(previous.get());
        LOGGER.debug("finished deleting previous job");

        //get the system user
        LOGGER.debug("about getting the default system user");
        //save notification job as new


        BillTransaction billTransaction = billTransactionService.getRepository().findOne(originalNotificationJob.getBillTransactionId());

        NotificationType notificationType = notificationTypeService.getRepository()
                .findOne(originalNotificationJob.getNotificationTypeId());

            NotificationHistory notificationHistory = NotificationHistory.builder()
                    .billTransaction(billTransaction)
                    .notificationDate(originalNotificationJob.getNotificationDate())
                    .notificationType(notificationType)
                    .status(AppConstant.NEW_ENTITY)
                    .build();

            LOGGER.debug("about to save the notification history object");
            notificationHistoryService.saveNew(notificationHistory,
                    xUserService.getSystemAsCurrentLoggedInUser());
            //check for job next schedule

            LOGGER.debug("calculating time for next job");

            int frequency =
                   billTransaction.getBill().getBillNotificationFrequency();

            ZonedDateTime nextNotificationDate = ZonedDateTime.now().plusDays(frequency);

            //build and create the next job to be sent
            LOGGER.debug("building next notification job to be sent");

            NotificationJob nextJob = NotificationJob.builder()
                    .billTransaction(billTransaction)
                    .notificationDate(nextNotificationDate)
                    .notificationType(notificationType)
                    .status(AppConstant.NEW_ENTITY)
                    .build();


        LOGGER.debug("about to save the next alert job");
        notificationJobService.saveNew(nextJob, xUserService.getSystemAsCurrentLoggedInUser());

        //originalNotificationJob.getBillTransaction().getBill().getBillNotificationFrequency();

    }
}
