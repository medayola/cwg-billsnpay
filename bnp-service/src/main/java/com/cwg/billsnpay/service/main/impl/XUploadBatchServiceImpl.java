package com.cwg.billsnpay.service.main.impl;

import com.cwg.billsnpay.domain.BatchUploadSchedule;
import com.cwg.billsnpay.domain.UploadBatch;
import com.cwg.billsnpay.domain.UploadBatchConsumer;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.service.CustomUploadReportDto;
import com.cwg.billsnpay.repository.BillTransactionRepository;
import com.cwg.billsnpay.security.domain.XCurrentAppUserDto;
import com.cwg.billsnpay.service.gen.BatchUploadScheduleService;
import com.cwg.billsnpay.service.gen.UploadBatchConsumerService;
import com.cwg.billsnpay.service.gen.UploadBatchService;
import com.cwg.billsnpay.service.main.XUploadBatchService;
import com.cwg.billsnpay.service.main.XUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.inject.Inject;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 02 21,2017 10:54 AM
 */

@Service
public class XUploadBatchServiceImpl implements XUploadBatchService {

    private static Logger LOGGER = LoggerFactory.getLogger(XUploadBatchServiceImpl.class);

    @Inject
    private UploadBatchConsumerService uploadBatchConsumerService;

    @Inject
    private BatchUploadScheduleService batchUploadScheduleService;

    @Inject
    private UploadBatchService uploadBatchService;

    @Inject
    private XUserService xUserService;

    @Inject
    private BillTransactionRepository billTransactionRepository;

    @Override
    public CustomUploadReportDto uploadBatch2CustomUploadReportDto(UploadBatch uploadBatch) {

        LOGGER.debug("about to convert the upload batch {} to custom upload dto {} ", uploadBatch.getId());

        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd-MM-yyyy");

        String scheduledFrequency = "";

        String lastUploadedDate = "";
        String nextScheduledUpload = null;
        boolean isActive = false;

        String currentStatus = "Completed";

        if(AppConstant.Flag.YES.equals(uploadBatch.getRecurrentFlag())){

            if(AppConstant.Frequency.MONTHLY.equals(uploadBatch.getRecurrentFrequency())){

                scheduledFrequency = "Monthly";

            }else if(AppConstant.Frequency.YEARLY.equals( uploadBatch.getRecurrentFrequency())){

                scheduledFrequency = "Yearly";
            }

            Pageable pageable = new PageRequest(0,1);
            //find the last successful
            //can make this better, update a field every time the update runs
            Page<BatchUploadSchedule> foundSchedules =
                    batchUploadScheduleService.getRepository().getNSuccessfulScheduledUploads(pageable, uploadBatch);

            if(foundSchedules.getTotalElements() > 0){

                ZonedDateTime lastModified =
                        foundSchedules.getContent().get(0).getLastModifiedDate();

                //this should really never happen, setting the last modified incase date was not updated,
                //when it was modified
                if(lastModified == null){
                    lastModified = foundSchedules.getContent().get(0).getScheduledDate();
                }

                lastUploadedDate = (lastModified != null)?lastModified.format(format) : uploadBatch.getCreatedDate().format(format);

            }else{
                lastUploadedDate = uploadBatch.getCreatedDate().format(format);
            }
            //find the current upload schedule

            List<BatchUploadSchedule> found =
                    batchUploadScheduleService.getRepository().getPendingScheduleByUploadBatch(uploadBatch);

            if(found.size() > 0){
                LOGGER.debug("the next scheduled date should be ");
                nextScheduledUpload = found.get(0).getScheduledDate().format(format);
                currentStatus = "Running";
                isActive = true;
            }

        }


        return CustomUploadReportDto.builder()
                //how do i get this
                .lastUploadDate(lastUploadedDate)
                .uploadedOn(uploadBatch.getCreatedDate().format(format))
                .uploadType((AppConstant.Flag.YES.equals(uploadBatch.getRecurrentFlag()))? "Recurrent Upload" : "Single Upload" )
                .uploadBatchId(uploadBatch.getId())
                .scheduledFrequency(scheduledFrequency)
                .isActive(isActive)
                .currentStatus(currentStatus)
                .nextScheduledUpload(nextScheduledUpload)
                .numberOfConsumersBilled(billTransactionRepository
                        .getCountBillTransactionsByUploadBatch(uploadBatch))
                .billName(uploadBatch.getBillName())
                .build();
    }

    @Override
    public List<CustomUploadReportDto> uploadBatches2CustomUploadReportDtos(List<UploadBatch> uploadBatches) {
        LOGGER.debug("converting upload batch list to the custom dto");
        return uploadBatches.stream().map(this::uploadBatch2CustomUploadReportDto).collect(Collectors.toList());
    }

    @Override
    public UploadBatch cancelScheduledBatchUpload(String uploadBatchId) {

        LOGGER.debug("about to delete upload batch id {} ", uploadBatchId);

        if(uploadBatchId != null){
            //find upload Batch
           Optional<UploadBatch> foundBatch =  uploadBatchService.findByID(uploadBatchId);

            if(foundBatch.isPresent()){
                LOGGER.debug("valid upload batch found, will update status to deleted");
                UploadBatch uploadBatch = foundBatch.get();

                //find all scheduled updates and update status to canceled too

                List<BatchUploadSchedule> foundSchedules = batchUploadScheduleService.getRepository().getPendingScheduleByUploadBatch(uploadBatch);

                LOGGER.debug("found a total of {} pending uploads ", foundSchedules.size());

                foundSchedules.stream().forEach(batchUploadSchedule -> {
                    batchUploadSchedule.setBatchUploadStatus(AppConstant.BatchUploadStatus.CANCELED);
                    try{

                        batchUploadScheduleService.saveUpdate(batchUploadSchedule, xUserService.getSystemAsCurrentLoggedInUser());

                    }catch (Exception e){
                        LOGGER.error("error updating schedule to canceled");
                        LOGGER.error(e.getMessage());
                    }

                });

                return uploadBatch;
            }
        }

        return null;
    }

    public BatchUploadSchedule createNextSchedule(UploadBatch uploadBatch, ZonedDateTime lastUploadDate, XCurrentAppUserDto xCurrentAppUserDto){

        ZonedDateTime scheduledDate = ZonedDateTime.now();

        if(AppConstant.Frequency.MONTHLY.equals(uploadBatch
                .getRecurrentFrequency())){

            LOGGER.debug("found monthly schedule, will create for the next month only to start the chain");
            scheduledDate = lastUploadDate.plusMonths(1);

        }else if(AppConstant.Frequency.YEARLY.equals(uploadBatch
                .getRecurrentFrequency())){

            LOGGER.debug("found monthly schedule, will create for the next year only to start the chain");
            scheduledDate = lastUploadDate.plusYears(1);

        }


        BatchUploadSchedule batchUploadSchedule =
                BatchUploadSchedule.builder()
                        .status(AppConstant.NEW_ENTITY)
                        .uploadBatch(uploadBatch)
                        .scheduledDate(scheduledDate)
                        .batchUploadStatus(AppConstant.BatchUploadStatus.OPEN)
                        .build();

        LOGGER.debug("about saving batch upload schedule for date");
        BatchUploadSchedule createdSchedule =
                batchUploadScheduleService.saveNew(batchUploadSchedule, xCurrentAppUserDto);

        LOGGER.debug("finished creating the schedule");

        return createdSchedule;
    }

    @Async
    @Override
    public void saveUploadBatchConsumers(List<UploadBatchConsumer> uploadBatchConsumerList, XCurrentAppUserDto xCurrentAppUserDto) {

        LOGGER.debug("about to save upload batch consumers to be tracked, for the first time");

        UploadBatch uploadBatch = null;

        for(UploadBatchConsumer uploadBatchConsumer : uploadBatchConsumerList){

            LOGGER.debug("about saving an upload batch consumer");
            UploadBatchConsumer savedUploadBatchConsumer =
                    uploadBatchConsumerService.saveNew(uploadBatchConsumer, xCurrentAppUserDto);
            uploadBatch = uploadBatchConsumer.getUploadBatch();

            LOGGER.debug("finished saving upload batch consumer {} ", savedUploadBatchConsumer.getId());
        }

        //now create the next batch upload schedule
        if(uploadBatch != null){

            if(AppConstant.Flag.YES.equals(uploadBatch.getRecurrentFlag())){

                LOGGER.debug("about scheduling next batch upload");
                //calculate the next date for the next upload
                ZonedDateTime lastDate = ZonedDateTime.now();
                BatchUploadSchedule saved = createNextSchedule(uploadBatch, lastDate, xCurrentAppUserDto);
                LOGGER.debug("created schedule {} ", saved.getId());
            }

        }

    }
}
