package com.cwg.billsnpay.web.controller;

import com.cwg.billsnpay.domain.BillTransaction;
import com.cwg.billsnpay.domain.Biller;
import com.cwg.billsnpay.domain.UploadBatch;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.domain.BillTransactionDto;
import com.cwg.billsnpay.dto.service.BillerConsumerTransactionDto;
import com.cwg.billsnpay.dto.service.CustomUploadReportDto;
import com.cwg.billsnpay.service.gen.BillTransactionService;
import com.cwg.billsnpay.service.gen.UploadBatchService;
import com.cwg.billsnpay.service.main.XBillTransactionService;
import com.cwg.billsnpay.service.main.XUploadBatchService;
import com.cwg.billsnpay.service.main.XUserService;
import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

import javax.inject.Inject;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 12 07,2016 1:44 PM
 */
@PreAuthorize("hasRole('" + AppConstant.RoleConstant.ROLE_BILLER + "')")
@Component
@Scope("view")
public class BillerReportController  extends  AbstractBaseBackingBean{

    @Inject
    private XBillTransactionService xBillTransactionService;

    private static Logger LOGGER = LoggerFactory.getLogger(BillerReportController.class);

    @Getter@Setter
    private BillerConsumerTransactionDto billerConsumerTransactionDto;

    @Inject
    private XUploadBatchService xUploadBatchService;

    @Getter@Setter
    private BillTransactionDto billTransactionToEdit;

    @Inject
    private UploadBatchService uploadBatchService;

    @Getter@Setter
    private List<BillTransactionDto> foundTransactions;

    @Getter@Setter
    private List<BillTransactionDto> filteredTransactions;

    @Getter@Setter
    private List<CustomUploadReportDto> foundUploads;

    @Getter@Setter
    private List<CustomUploadReportDto> filteredUploads;

    @Inject
    private BillTransactionService billTransactionService;

    @Inject
    private XUserService xUserService;



    @Getter@Setter
    private String reportType;

    @Getter@Setter
    private String reportName;

    @Getter@Setter
    private String statusUpdateType;


    private CustomUploadReportDto customUploadReportToDelete;

    @Getter@Setter
    private Biller biller;

    private Biller getBiller() {

        if (biller == null) {


            Optional<Biller> billerOptional =
                    xUserService.getBillerAdminAssignedBiller(currentUser().getCurrentUserId());

            if (billerOptional.isPresent()) {

                biller = billerOptional.get();
            }

        }

        return biller;
    }

    public boolean filterByDate(Object value, Object filter, Locale locale) {

        if( filter == null ) {
            return true;
        }

        if( value == null ) {
            return false;
        }

/*        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy hh:mm:ss:SSS a X")
                .withLocale(Locale.ENGLISH).withZone(ZoneId.of("Asia/Kolkata"));*/
        ZonedDateTime first = (ZonedDateTime)value;
        ZonedDateTime second = ZonedDateTime.ofInstant(((Date)filter).toInstant(),
                ZoneId.systemDefault());


        Comparator<ZonedDateTime> comparator = Comparator.comparing(
                zdt -> zdt.truncatedTo(ChronoUnit.DAYS));
        LOGGER.debug("comparator {} ", comparator.compare(first, second));

        int com = comparator.compare(first, second);

        if(com == 0 ) return true ; else return false;

    }

    public void checkBiller(){

        Biller biller = getBiller();

        if(biller == null){

            redirect("/");
            return;
        }

    }

    public void getUploadedConsumers(){

        Object found = getFromSession("customUploadReportDto");
        if(found == null){
            redirect("/app/biller/reports/uploaded.srf");
        }

        try{
            addToSession("customUploadReportDto", null);
            CustomUploadReportDto customUploadReportDto = (CustomUploadReportDto) found;

           List<BillTransaction> billTransactions =
                   billTransactionService.getRepository()
                           .findByUploadBatchId(customUploadReportDto.getUploadBatchId());

           foundTransactions =  (List<BillTransactionDto>)
                            billTransactionService.entities2DTOs(billTransactions);


        }catch (Exception e){
            LOGGER.error("invalid data access");
            redirect("/app/biller/reports/uploaded.srf");
        }
    }

    public void setSelectedCustomUploadReportForCanceling(CustomUploadReportDto customUploadReportDto){

        LOGGER.debug("user has chosen customupload report dto {} ", customUploadReportDto.getUploadBatchId());
        customUploadReportToDelete = customUploadReportDto;
        LOGGER.debug("finished adding custom {} for deleting  ", customUploadReportDto.getUploadBatchId());
    }

    public void viewUploadManifest(CustomUploadReportDto customUploadReportDto){
        LOGGER.debug("custom upload report selected is {} ", customUploadReportDto);
        addToSession("customUploadReportDto", customUploadReportDto);
        redirect("/app/biller/reports/uploaded-consumers.srf");
    }

    public void cancelScheduledUpload(){

        LOGGER.debug("about to cancel uploaded batch");

        try{
            UploadBatch uploadBatch =
                    xUploadBatchService.cancelScheduledBatchUpload(customUploadReportToDelete.getUploadBatchId());

            if(uploadBatch != null){
                LOGGER.debug("successfully canceld batch {} ", uploadBatch.getId());
                //update the batches
                updateUploadBatches();
                addSuccessMessage("Schedule Successfully canceled");
            }else{
                addErrorMessage("Can not perform action at the moment, please try again later");
            }

        }catch (Exception e){
            LOGGER.error(e.getMessage());
            addErrorMessage("Can not perform action at the moment, please try again later");
        }
    }

    public void getOfflineReportData(){

        Biller biller = getBiller();

        if(biller == null){

            redirect("/");
            return;
        }

        Optional<BillerConsumerTransactionDto>  billerConsumerTransactionDto =
                xBillTransactionService.getBillTransactionByBiller(biller.getId());

        if(billerConsumerTransactionDto.isPresent()){

            this.billerConsumerTransactionDto = billerConsumerTransactionDto.get();
            foundTransactions = this.billerConsumerTransactionDto.getOfflinePaidBillTransactionDto();
        }
    }

    public void getBillerUploadBatches(){
        Biller biller = getBiller();
        if(biller == null){
            redirect("/");
            return;
        }

        LOGGER.debug("about to get all batches uploaded for the biller {} ", biller.getName());
        updateUploadBatches();

    }

    private void updateUploadBatches(){

        List<UploadBatch> uploads =
                uploadBatchService.getRepository().findAllUploadBatchByBiller(biller);

        LOGGER.debug("converting to the custom list found a size of {} ", uploads.size());
        foundUploads =
                xUploadBatchService.uploadBatches2CustomUploadReportDtos(uploads);

        LOGGER.debug("total number of found uploads are {} ", foundUploads.size());
    }

    public void getUnpaidReportData(){

        Biller biller = getBiller();

        if(biller == null){

            redirect("/");
            return;
        }

        Optional<BillerConsumerTransactionDto>  billerConsumerTransactionDto =
                xBillTransactionService.getBillTransactionByBiller(biller.getId());

        if(billerConsumerTransactionDto.isPresent()){

            this.billerConsumerTransactionDto = billerConsumerTransactionDto.get();
            foundTransactions = this.billerConsumerTransactionDto.getPendingBillTransactionDto();
        }

    }

    public void getPaidReportData(){

        Biller biller = getBiller();

        if(biller == null){

            redirect("/");
            return;
        }

        Optional<BillerConsumerTransactionDto>  billerConsumerTransactionDto =
                xBillTransactionService.getBillTransactionByBiller(biller.getId());

        if(billerConsumerTransactionDto.isPresent()){

            this.billerConsumerTransactionDto = billerConsumerTransactionDto.get();
            foundTransactions = this.billerConsumerTransactionDto.getPaidBillTransactionDto();
        }

    }

    //set selected bill transaction to edit
    public void setSelectedTransaction(BillTransactionDto selectedTransaction){
        billTransactionToEdit = selectedTransaction;
        LOGGER.debug("selected transaction is {} ", billTransactionToEdit);
    }

    public void updateBillStatus(){
        LOGGER.debug("about to update bill status");

        LOGGER.debug("update type is {} ", statusUpdateType);

        //paid offline
        if("O".equals(statusUpdateType)){

            boolean isUpdateSuccessful = xBillTransactionService.updateBillTransactionForOfflinePayment(billTransactionToEdit.getBillReference(),
                    currentUser());

            if(isUpdateSuccessful){

                addSuccessMessage("Bill Status Updated to Paid Offline");
                foundTransactions.remove(billTransactionToEdit);
            }

        }else if("C".equals(statusUpdateType)){

            boolean isUpdatedSuccessfully = xBillTransactionService.cancelBillTransaction( billTransactionToEdit.getBillReference(),
                    currentUser());
            if(isUpdatedSuccessfully){

                addSuccessMessage("Successfully Canceled bill");

                foundTransactions.remove(billTransactionToEdit);
                //update the list

            }else{

                addErrorMessage("Failed updating bill status");
            }


        }else{

            addErrorMessage("Invalid option");
        }

    }

    public void getReportData(){

        LOGGER.debug("get report data");

        checkBiller();

        Optional<BillerConsumerTransactionDto> billerConsumerTransactionDto;

        if(reportType == null){

            redirect("/app/biller/reports/home.srf");

        }else if(reportType.equals("paidBills")){

            billerConsumerTransactionDto =
                    xBillTransactionService.getBillTransactionByBiller(biller.getId());

            if(billerConsumerTransactionDto.isPresent()){

                this.billerConsumerTransactionDto = billerConsumerTransactionDto.get();
                foundTransactions = this.billerConsumerTransactionDto.getPaidBillTransactionDto();
            }

        }else if(reportType.equals("unpaidBills")){

            billerConsumerTransactionDto =
                    xBillTransactionService.getBillTransactionByBiller(biller.getId());

            if(billerConsumerTransactionDto.isPresent()){

                this.billerConsumerTransactionDto = billerConsumerTransactionDto.get();
                foundTransactions = this.billerConsumerTransactionDto.getPendingBillTransactionDto();
            }
        }


  /*      if(billerConsumerTransactionDto.isPresent()){

            this.billerConsumerTransactionDto = billerConsumerTransactionDto.get();
            foundTransactions = this.billerConsumerTransactionDto.getPaidBillTransactionDto();
        }*/

    }

    public void initReportController(){

     LOGGER.debug("about to init the report controller");

        Biller biller = getBiller();

        if(biller == null){

            redirect("/");
            return;
        }

      /*  Optional<BillerConsumerTransactionDto> billerConsumerTransactionDto =
                xBillTransactionService.getBillTransactionByBiller(biller.getId());

        if(billerConsumerTransactionDto.isPresent()){

            this.billerConsumerTransactionDto = billerConsumerTransactionDto.get();
            foundTransactions = this.billerConsumerTransactionDto.getPaidBillTransactionDto();
        }*/

    }

}
