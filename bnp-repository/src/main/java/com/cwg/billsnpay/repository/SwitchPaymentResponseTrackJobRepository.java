package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.SwitchPaymentResponseTrackJob;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.ZonedDateTime;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 6/12/17 4:53 PM
 */
public interface SwitchPaymentResponseTrackJobRepository extends JpaRepository<SwitchPaymentResponseTrackJob, String> {

    @Query("select n from SwitchPaymentResponseTrackJob n where n.triggerTime <= ?1 and n.status = 'N' ")
    Page<SwitchPaymentResponseTrackJob> findAllDueTriggers(ZonedDateTime currentTime, Pageable pageable);

}
