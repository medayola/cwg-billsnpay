package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.BillTransaction;
import com.cwg.billsnpay.domain.NotificationJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  08:53 PM
 * -------------------------------------------------------------
 */
public interface NotificationJobRepository extends JpaRepository<NotificationJob, String> {


    @Query("select n from NotificationJob n where n.billTransaction = ?1 ")
    Optional<NotificationJob> findByBillTransactionId(BillTransaction billTransaction);

    @Query("select n from NotificationJob n where n.notificationDate <= CURRENT_DATE")
    List<NotificationJob> findPendingNotificationJobs();
}