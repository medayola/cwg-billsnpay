package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.ServiceTemp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  08:53 PM
 * -------------------------------------------------------------
 */
public interface ServiceTempRepository extends JpaRepository<ServiceTemp, String> {


    @Query("select x from ServiceTemp x where x.id = ?1 and x.status <> 'P' ")
    Optional<ServiceTemp> findOneUnpaidService(String id);

    @Query("select x from ServiceTemp x where x.switchTransactionId = ?1 and x.status <> 'P' ")
    Optional<ServiceTemp> findOneUnpaidByTransaction(String transactionId);

    @Query("select x from ServiceTemp x where x.switchTransactionId = ?1 and x.status = 'P' ")
    Optional<ServiceTemp> findOnePaidBySwitchTransactionId(String switchTransactionId);

}