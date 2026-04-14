package com.cwg.billsnpay.service.main;

import com.cwg.billsnpay.domain.BatchUploadSchedule;
import com.cwg.billsnpay.domain.UploadBatch;
import com.cwg.billsnpay.domain.UploadBatchConsumer;
import com.cwg.billsnpay.dto.service.CustomUploadReportDto;
import com.cwg.billsnpay.security.domain.XCurrentAppUserDto;

import java.time.ZonedDateTime;
import java.util.List;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 02 21,2017 10:53 AM
 */
public interface XUploadBatchService {


    void saveUploadBatchConsumers(List<UploadBatchConsumer> uploadBatchConsumerList, XCurrentAppUserDto xCurrentAppUserDto);

    BatchUploadSchedule createNextSchedule(UploadBatch uploadBatch, ZonedDateTime lastUploadDate, XCurrentAppUserDto xCurrentAppUserDto);

    CustomUploadReportDto uploadBatch2CustomUploadReportDto(UploadBatch uploadBatch);

    UploadBatch cancelScheduledBatchUpload(String uploadBatchId);

    List<CustomUploadReportDto> uploadBatches2CustomUploadReportDtos(List<UploadBatch> uploadBatches);
}
