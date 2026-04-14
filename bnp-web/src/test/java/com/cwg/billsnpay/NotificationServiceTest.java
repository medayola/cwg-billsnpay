package com.cwg.billsnpay;

import com.cwg.billsnpay.domain.BillTransaction;
import com.cwg.billsnpay.domain.NotificationJob;
import com.cwg.billsnpay.domain.NotificationType;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.service.main.impl.XNotificationServiceImpl;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 11 23,2016 5:21 AM
 */
public class NotificationServiceTest extends AbstractBaseTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationServiceTest.class);


    @Test
    public void testGetUnTrackedNotifications(){

        LOGGER.debug("about to find all un tracked notifications");
        Pageable pageable = new PageRequest(0,100);

        Page<BillTransaction> page =
                billTransactionService.getRepository()
                        .findBillTransactionsWithoutScheduledNotifications(pageable,
                                AppConstant.PaymentStatus.NOT_PAID);

        LOGGER.debug("total elements is {} ", page.getTotalElements());
        for (BillTransaction billTransaction : page.getContent()){

            if(billTransaction.getAppUser().getAppUserDetail() != null){
                LOGGER.debug("found trans is {} {}",
                        billTransaction.getAppUser().getAppUserDetail().getFirstName(),
                        billTransaction.getAppUser().getAppUserDetail().getLastName());
            }

        }

    }


    @Test
    public void testCreateReminderNotification(){

        Optional<BillTransaction> tran =
                billTransactionService.findByID("8A8C0187C5954FE6BF9405FE0D9F8C5A");

        Optional<NotificationType> notificationType =
                notificationTypeService.findByID(AppConstant.NotificationType.SMS);

        NotificationJob nextJob = NotificationJob.builder()
                .billTransaction(tran.get())
                .notificationDate(ZonedDateTime.now().minusDays(1))
                .notificationType(notificationType.get())
                .status(AppConstant.NEW_ENTITY)
                .build();


        LOGGER.debug("about to save the next alert job");
        notificationJobService.saveNew(nextJob, xUserService.getSystemAsCurrentLoggedInUser());

    }



    @Test
    public void testNewBillNotificationSend(){

        //find the bill, and create transaction records
        HashMap<String, String> data = new HashMap<>();
        data.put(XNotificationServiceImpl.OPTIONAL_DATA_KEY_BILL_TRANSACTION_ID,
                "19F0AA92F1374162991D9E9BDAB51B38");

        xNotificationService.sendNotification(AppConstant.NotificationType.SYSTEM_NEW_BILL,
                "64D951131C41437DBFD47BE8BA7AB378", data);
    }


    @Test
    public void testNewConsumerNotificationSend(){

        HashMap<String, String> data = new HashMap<>();
        data.put("token", "UG5QPVM");
        xNotificationService.sendNotification(AppConstant.NotificationType.SYSTEM_NEW_CONSUMER,
                "64D951131C41437DBFD47BE8BA7AB378", data);
    }


    @Test
    public void testCreateBillTransactionNotification(){

        LOGGER.debug("about to send create test transaction notification to queue");


        getXCurrentAppUserDto("a@m.com", "1");
        Optional<List<BillTransaction>> foundtransactions =
                    xBillerService.searchBillTransactionByBillReference("1");

        if(foundtransactions.isPresent()){
            for(BillTransaction billTransaction : foundtransactions.get()){

                xNotificationService.createBillTransactionNotification(billTransaction,
                        getXCurrentAppUserDto("a@m.com", "1"), false);
                LOGGER.debug("finished creating notification");

            }
        }

    }
}
