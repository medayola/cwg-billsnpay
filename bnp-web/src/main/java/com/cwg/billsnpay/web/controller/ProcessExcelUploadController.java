package com.cwg.billsnpay.web.controller;

import com.cwg.billsnpay.dto.service.UploadedBillTemplateDto;
import com.cwg.billsnpay.service.main.XBillTransactionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

import static com.cwg.billsnpay.web.controller.CustomerUploadController.UPLOADED_BILLS;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 11 28,2016 7:59 AM
 */

@Component
@Scope("view")
public class ProcessExcelUploadController extends AbstractBaseBackingBean{

    private UploadedBillTemplateDto uploadedBillTemplateDto;

    @Autowired
    private XBillTransactionService xBillTransactionService;

    private static Logger LOGGER = LoggerFactory.getLogger(ProcessExcelUploadController.class);

    @PostConstruct
    public void init(){

        LOGGER.debug("about to upload transactions. this is a one way method");

        uploadedBillTemplateDto =
                (UploadedBillTemplateDto) getFromSession(UPLOADED_BILLS);

        if(uploadedBillTemplateDto == null){
            LOGGER.debug("dto is null");
            redirect("/app/biller/bs/bills/templates.srf");
        }

    }


   /* public void upload(){

        LOGGER.debug("about to call uploadBillTransactions");

        if(uploadedBillTemplateDto != null ){

            if(uploadedBillTemplateDto.isFileUploadValid()){


                LOGGER.debug("about to upload bills now");
                xBillTransactionService.uploadBillTransactions(uploadedBillTemplateDto);
                LOGGER.debug("finished uploading");
                addToSession(UPLOADED_BILLS, null);
                FacesContext.getCurrentInstance().addMessage(null,  new FacesMessage("Success", "successfully updated"));
                redirect("/app/biller/bs/bills/templates.srf");
            }
        }else{

            LOGGER.error("invalid message command");
            FacesMessage message = new FacesMessage("Failed", "invalid command");
            FacesContext.getCurrentInstance().addMessage(null, message);
        }

    }*/
}
