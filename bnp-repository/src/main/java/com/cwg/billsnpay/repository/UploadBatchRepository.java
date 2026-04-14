package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.Biller;
import com.cwg.billsnpay.domain.UploadBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
/**
 * added manually
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: Jan 24, 2017 3:03:49 AM
 * -------------------------------------------------------------
 */
public interface UploadBatchRepository extends JpaRepository<UploadBatch, String> {


    @Query("select u from UploadBatch u where u.status != 'D' and u.bill.biller = ?1 order by u.createdDate desc  ")
    List<UploadBatch> findAllUploadBatchByBiller(Biller biller);

}