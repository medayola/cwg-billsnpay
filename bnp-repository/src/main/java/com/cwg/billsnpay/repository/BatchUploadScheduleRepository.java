package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.BatchUploadSchedule;
import com.cwg.billsnpay.domain.UploadBatch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
public interface BatchUploadScheduleRepository extends JpaRepository<BatchUploadSchedule, String> {



    @Query("select b from BatchUploadSchedule b where b.scheduledDate <= CURRENT_DATE " +
            "and b.batchUploadStatus = 'O' and b.status !='D' ")
    List<BatchUploadSchedule> getPendingScheduledUploads();


    @Query("select b from BatchUploadSchedule b where b.status != 'D' and b.uploadBatch = ?1 and b.batchUploadStatus = 'O' ")
    List<BatchUploadSchedule> getPendingScheduleByUploadBatch(UploadBatch uploadBatch);


    @Query("select b from BatchUploadSchedule b where b.batchUploadStatus = 'U' and b.uploadBatch = ?1" +
            " order by b.createdDate DESC")
    Page<BatchUploadSchedule> getNSuccessfulScheduledUploads(Pageable pageable, UploadBatch uploadBatch);
}