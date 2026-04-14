package com.cwg.billsnpay.web.controller;

import com.cwg.billsnpay.domain.BillTransaction;
import com.cwg.billsnpay.domain.Payment;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.domain.xtras.ID;
import com.cwg.billsnpay.dto.service.CustomBillDtoWrapper;
import com.cwg.billsnpay.dto.service.PaymentReceiptDto;
import com.cwg.billsnpay.dto.service.XGenericMailDto;
import com.cwg.billsnpay.service.gen.BillTransactionService;
import com.cwg.billsnpay.service.main.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.primefaces.context.RequestContext;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.annotation.PostConstruct;
import javax.inject.Inject;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 12 01,2016 12:51 PM
 */

@Data
@Component
@Scope("view")
public class ReceiptController extends  AbstractBaseBackingBean {

    private String transactionId;

    private static Logger LOGGER = LoggerFactory.getLogger(ReceiptController.class);

    @Value("${receipt.file.download.path}")
    String receiptFileDownloadPath;

    @Inject
    private XBillTransactionService xBillTransactionService;

    @Inject
    private BillTransactionService billTransactionService;

    private BillTransaction billTransaction;

    private CustomBillDtoWrapper customBillDtoWrapper;

    private PaymentReceiptDto paymentReceiptDto;

    private Payment payment;

    private String paymentDate;

    private String pdfFile;

    private boolean showMakeAnotherDonationButton;

    private String returnUrl;

    private boolean containsExtraReceiptData;

    private String extraReceiptData;

    @Inject
    private XDocumentGeneratorService xDocumentGeneratorService;

    @Inject
    private XPaymentService xPaymentService;

    private StreamedContent file;

    @Getter@Setter
    private String feedback;

    @Getter@Setter
    private String email;

    @Getter
    @Setter
    private boolean showFeedBackForm;

    @Inject
    private XUserService xUserService;
    @Inject
    private XNotificationService xNotificationService;

    public void submitFeedBack(){

        if(feedback != null && email != null){

            try{

                if(feedback.trim().equals("") && email.trim().equals("")){

                    RequestContext.getCurrentInstance().execute("showError('Please all fields to submit')");
                    return;
                }

                List<String> emails = new ArrayList<>();

                emails.add("info@billsnpay.com");

                Map map = new HashMap();
                map.put("requesterEmail", email);
                map.put("requesterMessage", feedback);

                /*xUserService.findSystemAdminUsers().stream().forEach(appUserDtoWrapper -> {
                    emails.add(appUserDtoWrapper.getAppUser().getEmail());
                });*/

                XGenericMailDto xGenericMailDto =
                        XGenericMailDto.builder()
                                .emailBody(feedback)
                                .emailRecipients(emails)
                                .emailSubject("BillsNPay Feedback form")
                                .messageId(ID.generateUUIDString())
                                .notificationTemplateType(AppConstant.NotificationTemplateType.FEEDBACK)
                                .extraObject(map)
                                .build();

                xNotificationService.sendMail(xGenericMailDto);

                RequestContext.getCurrentInstance().execute("postFormSubmit('true')");
            }catch (Exception e){

                LOGGER.error(e.getMessage());
                RequestContext.getCurrentInstance().execute("postFormSubmit('false')");
            }

        }else{

            RequestContext.getCurrentInstance().execute("showError('Please all fields to submit')");

        }

    }


    @PostConstruct
    public void init(){

        LOGGER.debug("transaction id is {} ", transactionId);

    }

    @Getter@Setter
    private BigDecimal amountPaid;

    public void printReceipt(){

        LOGGER.debug("about to find bill by id");


        //used to track if showing the feed back form is necessary


        if(transactionId == null){

            redirect("/");
        }

        DateTimeFormatter format = DateTimeFormatter
                .ofPattern("MMM d yyyy  hh:mm a");



        billTransaction =
                billTransactionService.getRepository().findOne(transactionId);


        if(billTransaction == null){

            redirect("/");
        }


        if(!billTransaction.getPaymentStatus().getId().equals(AppConstant.PaymentStatus.PAID)){

            redirect("/");
        }

        amountPaid = billTransaction.getAmountPayable();


        LOGGER.debug("found bill transaction is {} ", billTransaction.getId());

        if(!StringUtils.isEmpty(billTransaction.getExtraReceiptData())){

            containsExtraReceiptData = true;
            extraReceiptData = billTransaction.getExtraReceiptData();

        }

        Optional<Payment> optional = xPaymentService.getLastPaymentRecord(billTransaction);
        if(optional.isPresent()){

            payment = optional.get();
            paymentDate = payment.getPaymentDate().format(format);
            amountPaid = payment.getAmountPaid();
        }

       Optional<CustomBillDtoWrapper> wrapperOptional =
               xBillTransactionService.findBillTransactionBreakdown(billTransaction.getId());

        customBillDtoWrapper = wrapperOptional.get();


        Object showFeedbackObject = getFromSession(SHOW_FEEDBACK_KEY);

        if(showFeedbackObject != null){

            showFeedBackForm = (boolean) showFeedbackObject;
            addToSession(SHOW_FEEDBACK_KEY, false);

        }


        Object object = getFromSession("receipt");

        if(object != null){



            paymentReceiptDto = (PaymentReceiptDto)object;
            addToSession("receipt", null);
            LOGGER.debug("payment receipt {} ", paymentReceiptDto);
            showMakeAnotherDonationButton = false;

            if(billTransaction.getBill().getBiller().equals(AppConstant.BillerType.NGO)){

                Object fromSession = getFromSession(RETURL_URL_KEY);

                if(fromSession != null){

                    returnUrl = (String) fromSession;
                    if(!StringUtils.isEmpty(returnUrl)){

                        showMakeAnotherDonationButton = true;
                        addToSession(RETURL_URL_KEY, "");
                    }
                }
            }

            try{


                pdfFile =
                        xDocumentGeneratorService.generatePdf(receiptFileDownloadPath
                        ,paymentReceiptDto, true);

                LOGGER.debug("generated pdf {} ", pdfFile);


            }catch (Exception e){

                LOGGER.error(e.getMessage());
            }
        }
        fileDownloadView();

    }


    public void prepareFile(){
        LOGGER.debug("preparing file for streaming");

        InputStream stream = null;
        try {


            stream = new FileInputStream(
                    new StringBuffer(receiptFileDownloadPath)
                            .append(pdfFile)
                            .toString());


            file = new DefaultStreamedContent(stream, "application/pdf", pdfFile);

        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }

    }


    public void fileDownloadView() {
        if(billTransaction != null ) {

            LOGGER.debug("Bill Transaction Reference is {}", billTransaction.getId());

            try{
                if(StringUtils.isEmpty(pdfFile)){

                    pdfFile = xDocumentGeneratorService.generatePdf(receiptFileDownloadPath,
                            billTransaction.getId());
                }

            }catch (Exception e){

                LOGGER.error(e.getMessage());
                LOGGER.error("could not create file");
                redirect("/");
            }


        }
    }

}
