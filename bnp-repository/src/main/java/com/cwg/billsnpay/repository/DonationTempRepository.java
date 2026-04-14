package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.DonationTemp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  08:53 PM
 * -------------------------------------------------------------
 */
public interface DonationTempRepository extends JpaRepository<DonationTemp, String> {

    @Query("select x from DonationTemp x where x.id = ?1 and x.status <> 'P'")
    Optional<DonationTemp> findOneUnpaidDonationTemp(String donationTempId);

    @Query("select x from DonationTemp x where x.switchTransactionId = ?1 " +
            "and x.status <> 'P' ")
    Optional<DonationTemp> findOneUnpaidDonationTempByTransaction(String transactionId);
}