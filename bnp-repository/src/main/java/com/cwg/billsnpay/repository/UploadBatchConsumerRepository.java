package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.UploadBatch;
import com.cwg.billsnpay.domain.UploadBatchConsumer;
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
public interface UploadBatchConsumerRepository extends JpaRepository<UploadBatchConsumer, String> {

    @Query("Select x from UploadBatchConsumer x where x.status != 'D' and x.uploadBatch = ?1 ")
    List<UploadBatchConsumer> findAllConsumersByUploadBatch(UploadBatch uploadBatch);
}