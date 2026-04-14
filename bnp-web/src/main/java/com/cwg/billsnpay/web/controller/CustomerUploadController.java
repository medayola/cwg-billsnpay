package com.cwg.billsnpay.web.controller;

import com.cwg.billsnpay.domain.Bill;
import com.cwg.billsnpay.domain.BillItem;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.domain.UploadBatchDto;
import com.cwg.billsnpay.dto.service.BillFormAmountField;
import com.cwg.billsnpay.dto.service.UploadedBillTemplateDto;
import com.cwg.billsnpay.dto.service.UploadedFileRowDto;
import com.cwg.billsnpay.service.gen.BillItemService;
import com.cwg.billsnpay.service.gen.BillService;
import com.cwg.billsnpay.service.main.XBillFileManagerService;
import com.cwg.billsnpay.service.main.XBillTransactionService;
import lombok.Getter;
import lombok.Setter;
import org.primefaces.event.FileUploadEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.ZonedDateTime;
import java.util.*;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 11 22,2016 1:46 AM
 */

@Component
@Scope("view")
public class CustomerUploadController extends AbstractBaseBackingBean {

    @Autowired
    private XBillFileManagerService xBillFileManagerService;

    @Getter@Setter
    private UploadedBillTemplateDto uploadedBillTemplateDto;

    @Autowired
    private XBillTransactionService xBillTransactionService;

    @Getter@Setter
    private boolean autoSchedule;

    @Getter@Setter
    private UploadBatchDto uploadBatchDto;

    public static String UPLOADED_BILLS = "uploaded.bills";

    @Getter@Setter
    private boolean isUploadedFile;

    @Getter@Setter
    private String templateId;

    @Inject
    private BillService billService;

    @Getter@Setter
    private List<UploadedFileRowDto> uploadedFileRowDtoList;

    @Getter@Setter
    private UploadedFileRowDto currentRow;

    @Autowired
    private BillItemService billItemService;

    @Getter@Setter
    private Bill selectedBill;

    @Getter@Setter
    private Date startDate;

    @Getter@Setter
    private Date dueDate;

    @Getter@Setter
    private BigDecimal currentTotal;

    @Getter@Setter
    private List<BillFormAmountField> billFormAmountFieldList;

    @Getter@Setter
    private boolean showUploadButton;

    @Getter@Setter
    private Character recurrentFlag;

    @Getter@Setter
    private String recurrentFrequency;

    @Getter@Setter
    private String customBillHeader;


    private static Logger LOGGER = LoggerFactory.getLogger(CustomerUploadController.class);

    public void resetForm(){

        startDate = new Date();
        dueDate = new Date();

        currentRow = UploadedFileRowDto.builder().build();
        //build the amount fields
        buildAmountFields();

    }

    public void initBillingForm(){

        showUploadButton = false;

        recurrentFlag = AppConstant.Flag.NO;


        LOGGER.debug("about to init billing form");


        if(StringUtils.isEmpty(templateId)){
            redirect("/");
            LOGGER.error("invalid page call");
            return;
        }

        Optional<Bill> foundBill =
                billService.findByID(templateId);

        if(!foundBill.isPresent()){

            redirect("/");
            return;
        }

        LOGGER.debug("finished loading bill template");


        selectedBill = foundBill.get();
        uploadedFileRowDtoList = new ArrayList<>();

        resetForm();



    }

    public void updateAmountTotals(){
        LOGGER.debug("update the current amount total");

        currentTotal = new BigDecimal(0);
        for(BillFormAmountField billFormAmountField : billFormAmountFieldList){

            currentTotal = currentTotal.add(billFormAmountField.getAmount());
        }
    }

    public void removeRow(UploadedFileRowDto uploadedFileRowDto){

        LOGGER.debug("about to remove uploaded file row dto");

        uploadedFileRowDtoList.remove(uploadedFileRowDto);

        LOGGER.debug("finished removing the uploaded file rows");

        if(uploadedFileRowDtoList.size() > 0){

            showUploadButton = true;
        }else{
            showUploadButton = false;
        }

    }


    public void addUploadFileRow(){

        LOGGER.debug("about to build upload file row");
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

        BigDecimal rowTotal = new BigDecimal(0);

        currentRow.setBillDueDate(sdf.format(dueDate));
        currentRow.setBillStartDate(sdf.format(new Date()));
        currentRow.setBillEndDate(sdf.format(dueDate));

        currentRow.setAmountPayable(currentTotal);

        //set the dynamic elements if it is a dynamic bill
        if(AppConstant.BillType.DYNAMIC.equalsIgnoreCase(selectedBill.getBillType().getId())){

            HashMap<String, BigDecimal > dynamicAmounts = new HashMap<>();
            LOGGER.debug("generating dynamic data");
            for(BillFormAmountField bfa : billFormAmountFieldList){
                LOGGER.debug("added amount is {} ", bfa.getAmount());
                rowTotal = rowTotal.add(bfa.getAmount());
                dynamicAmounts.put(bfa.getKey(), bfa.getAmount());
                currentRow.setAmountPayable(rowTotal);
            }
            LOGGER.debug("dynamic data generated is {} ", dynamicAmounts);

            currentRow.setDynamicBillItems(dynamicAmounts);
        }

        LOGGER.debug("finished building row, row build is {} ", currentRow);
        uploadedFileRowDtoList.add(currentRow);



        LOGGER.debug("now resetting the current row to get ready for new input");

        resetForm();

        if(uploadedFileRowDtoList.size() > 0){
            showUploadButton = true;
        }else{
            showUploadButton = false;
        }

        LOGGER.debug("size of current forms is {} ", uploadedFileRowDtoList.size());
    }


    public void billConsumers(){

        try{


            uploadedBillTemplateDto = UploadedBillTemplateDto.builder()
                    .bill(selectedBill)
                    .errorCount(0)
                    .fileUploadValid(true)
                    .uploadedBillTrnxCount(uploadedFileRowDtoList.size())
                    .uploadedFileRowDtos(uploadedFileRowDtoList)
                    .build();


            uploadBatchDto = UploadBatchDto.builder()
                    .billId(selectedBill.getId())
                    .recurrentFlag(AppConstant.Flag.NO)
                    .batchStartDate(ZonedDateTime.now())
                    //initialise to the current selected bill name
                    .customBillHeader(selectedBill.getName())
                    .build();


            LOGGER.debug("about to upload bills now");
            xBillTransactionService.uploadBillTransactions(uploadedBillTemplateDto, uploadBatchDto, currentUser());
            LOGGER.debug("finished uploading");
            addToSession(UPLOADED_BILLS, null);
            FacesContext.getCurrentInstance().addMessage(null,  new FacesMessage("Success", "successfully updated"));
            redirect("/app/biller/bs/bills/templates.srf");
            addSuccessMessage("Bills Uploaded Successfully");


        }catch (Exception e){

            LOGGER.error(e.getMessage());
        }


    }

    public void buildAmountFields(){

        LOGGER.debug("about to build bill form amount field list");
        currentTotal = new BigDecimal(0);

        Optional<List<BillItem>> billItems = billItemService.getRepository().findByBill(selectedBill);
        billFormAmountFieldList = new ArrayList<>();


        if(billItems.isPresent()){

            for(BillItem billItem : billItems.get()){
                BigDecimal amount = (billItem.getAmount() != null)? billItem.getAmount() : new BigDecimal(0);
                currentTotal = currentTotal.add(amount);

                billFormAmountFieldList.add(BillFormAmountField.builder()
                        .amount(currentTotal)
                        .key(billItem.getName() )
                        .label(billItem.getName() + " ("+selectedBill.getCurrency().getSymbol()+")")
                        .variableAmount((AppConstant.BillType.DYNAMIC.
                                equalsIgnoreCase(selectedBill.getBillType().getId())))
                        .build());


            }
        }

    }


    public void logCurrentAmounts(){

        LOGGER.debug("about to log all the current amounts ");

        for(BillFormAmountField billFormAmountField : billFormAmountFieldList){

            LOGGER.debug("field current value {} " , billFormAmountField);
        }
    }

    public void handleFileUpload(FileUploadEvent event) {

        LOGGER.debug("selected bill is {} ", selectedBill);
        LOGGER.debug("about to handle the file upload");
        FacesMessage message = new FacesMessage("Successful", event.getFile().getFileName() + " is uploaded.");
        LOGGER.debug( event.getFile().getFileName() + " is uploaded.");

        try{

            uploadedBillTemplateDto =
                 xBillFileManagerService.uploadBillTemplate(selectedBill,event.getFile().getInputstream());

            LOGGER.debug("uploadedBillTemplateDto {} ", uploadedBillTemplateDto);

            LOGGER.debug("adding to variable to context request");
            addToSession(UPLOADED_BILLS, uploadedBillTemplateDto);
            isUploadedFile = true;

            LOGGER.debug("about to redirect to the view page");

            redirect("/app/biller/bs/bills/template/confirm-upload.srf");

        } catch (Exception e){

            LOGGER.error(e.getMessage());
            message = new FacesMessage("Failed", event.getFile().getFileName() + " was not successfully " +
                    "updated.");
        }

        FacesContext.getCurrentInstance().addMessage(null, message);
    }

    public void upload(){

        LOGGER.debug("about to call uploadBillTransactions");

        if(uploadedBillTemplateDto != null ){

            if(uploadedBillTemplateDto.isFileUploadValid()){

                if(uploadBatchDto != null){

                    //fix to make sure the selected recurrent system remains null
                    if(uploadBatchDto.getRecurrentFlag().equals(AppConstant.Flag.NO)){
                        uploadBatchDto.setRecurrentFrequency(null);
                    }
                }
                LOGGER.debug("custom upload spec {} ", uploadBatchDto);
                LOGGER.debug("about to upload bills now");
                xBillTransactionService.uploadBillTransactions(uploadedBillTemplateDto, uploadBatchDto, currentUser());
                LOGGER.debug("finished uploading");
                addToSession(UPLOADED_BILLS, null);
                FacesContext.getCurrentInstance().addMessage(null,  new FacesMessage("Success", "successfully updated"));
                redirect("/app/biller/bs/bills/templates.srf");
                addSuccessMessage("Bills Uploaded Successfully");

            }
        }else{

            LOGGER.error("invalid message command");
            FacesMessage message = new FacesMessage("Failed", "invalid command");
            FacesContext.getCurrentInstance().addMessage(null, message);
        }

    }

    public void ping(){
        LOGGER.debug("ping");
    }

    public void confirmUploadFormStep(){

        LOGGER.debug("about to init the method confirmUploadFormStep()");

        uploadedBillTemplateDto =
                (UploadedBillTemplateDto) getFromSession(UPLOADED_BILLS);

        if(uploadedBillTemplateDto == null){
            LOGGER.debug("dto is null");

        }

        if(uploadedBillTemplateDto == null){
            LOGGER.error("redirect this is an invalid request");
            // redirect("/app/biller/bs/bills/templates.srf");
        }else{


            selectedBill = uploadedBillTemplateDto.getBill();

            LOGGER.debug("selected bill is {} ", selectedBill);
            LOGGER.debug("file valid is  {} ",
                    uploadedBillTemplateDto.isFileUploadValid());

            //build the batch dto init
            if(uploadBatchDto == null){

                LOGGER.debug("creating new instance of the uploadBatchDto");
                uploadBatchDto = UploadBatchDto.builder()
                        .billId(selectedBill.getId())
                        .recurrentFlag(AppConstant.Flag.NO)
                        .batchStartDate(ZonedDateTime.now())
                        //initialise to the current selected bill name
                        .customBillHeader(selectedBill.getName())
                        .build();

            }



        }

    }

}
