package com.app.base.notificationmanager.route.processor;

import com.cwg.billsnpay.domain.BatchUploadSchedule;
import com.cwg.billsnpay.domain.UploadBatchConsumer;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.domain.UploadBatchDto;
import com.cwg.billsnpay.dto.service.UploadedBillTemplateDto;
import com.cwg.billsnpay.dto.service.UploadedFileRowDto;
import com.cwg.billsnpay.service.gen.BatchUploadScheduleService;
import com.cwg.billsnpay.service.gen.UploadBatchConsumerService;
import com.cwg.billsnpay.service.gen.UploadBatchService;
import com.cwg.billsnpay.service.main.XBillTransactionService;
import com.cwg.billsnpay.service.main.XUploadBatchService;
import com.cwg.billsnpay.service.main.XUserService;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.inject.Inject;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 02 21,2017 12:33 PM
 */
@Component
public class UploadScheduledBillsProcessor implements Processor {


    @Inject
    private XUploadBatchService xUploadBatchService;

    @Inject
    private Gson gson;

    @Inject
    private XBillTransactionService xBillTransactionService;

    @Inject
    private UploadBatchService uploadBatchService;

    @Inject
    private XUserService xUserService;

    @Inject
    private UploadBatchConsumerService uploadBatchConsumerService;

    @Inject
    private BatchUploadScheduleService batchUploadScheduleService;

    private static Logger LOGGER = LoggerFactory.getLogger(UploadScheduledBillsProcessor.class);

    @Override
    public void process(Exchange exchange) throws Exception {

        LOGGER.debug("about to find all pending batch uploads");

        List<BatchUploadSchedule> batchUploadScheduleList =
                batchUploadScheduleService.getRepository().getPendingScheduledUploads();

        LOGGER.debug("found a total of {} upload batches that where previously scheduled ",
                batchUploadScheduleList.size());

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/mm/yyyy");

        //loop through all the scheduled batches
        for(BatchUploadSchedule batchUploadSchedule : batchUploadScheduleList){

            List<UploadedFileRowDto> uploadedFileRowDtos = new ArrayList<>();

            //get all the consumers who belong to the batch
            List<UploadBatchConsumer> batchConsumers = uploadBatchConsumerService.getRepository()
                    .findAllConsumersByUploadBatch(batchUploadSchedule.getUploadBatch());

            for(UploadBatchConsumer uploadBatchConsumer: batchConsumers){

                //composing dynamic bill items if any
                HashMap<String , BigDecimal> dynamicBillItems = null;

                //if it is a dynamic bill type
                if(AppConstant.BillType.DYNAMIC.equals(uploadBatchConsumer
                        .getUploadBatch().getBill().getBillType().getId())){

                    if(uploadBatchConsumer.getConsumerDynamicField() != null &&
                        uploadBatchConsumer.getConsumerDynamicField().trim() != ""){

                            try {

                                Type type = new TypeToken<Map<String, BigDecimal>>(){}.getType();

                                HashMap<String,Double> storedPrices =  (HashMap<String, Double>) gson.fromJson(uploadBatchConsumer.getConsumerDynamicField(), HashMap.class);

                                if(dynamicBillItems == null){
                                    dynamicBillItems = new HashMap<>();
                                }

                                //fix because of some weird bug

                                for(String key : storedPrices.keySet()){
                                    //
                                    dynamicBillItems.put(key, new BigDecimal(storedPrices.get(key)));
                                }

                            }catch (Exception e){

                                LOGGER.error(e.getMessage());
                            }

                    }
                }

                uploadedFileRowDtos.add(UploadedFileRowDto.builder()
                        .billDueDate(dateFormat.format(new Date()))
                        .billEndDate(dateFormat.format(new Date()))
                        .billStartDate(dateFormat.format(new Date()))
                        .dynamicBillItems(dynamicBillItems)
                        .email(uploadBatchConsumer.getAppUser().getEmail())
                        .memberAddress("")
                        .memberFirstName(uploadBatchConsumer.getAppUser().getAppUserDetail().getFirstName())
                        .memberLastName(uploadBatchConsumer.getAppUser().getAppUserDetail().getLastName())
                        .memberRegistrationNumber(uploadBatchConsumer.getUniqueId())
                        .nameToAppearOnInvoice(uploadBatchConsumer.getAppUser().getAppUserDetail().getFirstName()
                                + " " + uploadBatchConsumer.getAppUser().getAppUserDetail().getLastName())
                        .phoneNumber(uploadBatchConsumer.getAppUser().getAppUserDetail().getPhoneNumber())
                        .phoneNumberValid(true)
                        .build());

            }

            UploadBatchDto uploadBatchDto = uploadBatchService.entity2DTO(batchUploadSchedule.getUploadBatch());

            //set the current scheduled date as the current date
            uploadBatchDto.setCurrentUpdateDate(batchUploadSchedule.getScheduledDate());

            UploadedBillTemplateDto templateDto =
                    UploadedBillTemplateDto
                            .builder()
                            .bill(batchUploadSchedule.getUploadBatch().getBill())
                            .errorCount(0)
                            .fileUploadValid(true)
                            .uploadedBillTrnxCount(uploadedFileRowDtos.size())
                            .uploadedFileRowDtos(uploadedFileRowDtos).build();

            LOGGER.debug("about uploading scheduled bills");
            //upload transactions using the existing bill upload api
            xBillTransactionService.uploadBillTransactions(templateDto, uploadBatchDto,
                    xUserService.getSystemAsCurrentLoggedInUser());

            //calculate the next date and save, also update the current guy to closed
            batchUploadSchedule.setBatchUploadStatus(AppConstant.BatchUploadStatus.UPLOADED);
            LOGGER.debug("about to update the status of the batch schedule {} to closed ", batchUploadSchedule.getId());
            batchUploadScheduleService.saveUpdate(batchUploadSchedule, xUserService.getSystemAsCurrentLoggedInUser());
            LOGGER.debug("finished updating the status to closed");


            //create a new record for the next
            xUploadBatchService.createNextSchedule(batchUploadSchedule.getUploadBatch(), batchUploadSchedule.getScheduledDate(),
                    xUserService.getSystemAsCurrentLoggedInUser());

            LOGGER.debug("finished uploading scheduled bills");
        }
    }
}
