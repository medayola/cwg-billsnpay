package com.cwg.billsnpay.web.controller;

import com.cwg.billsnpay.domain.Bill;
import com.cwg.billsnpay.domain.Biller;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.service.gen.BillService;
import com.cwg.billsnpay.service.gen.TemplateService;
import com.cwg.billsnpay.service.main.XBillService;
import com.cwg.billsnpay.service.main.XUserService;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

import javax.inject.Inject;
import java.util.LinkedHashMap;
import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 7/5/17 12:17 PM
 */

@PreAuthorize("hasRole('" + AppConstant.RoleConstant.ROLE_BILLER + "')")
@Component
@Scope("view")
public class EditBillNotificationController extends AbstractBaseBackingBean {

    private final static Logger LOGGER = LoggerFactory.getLogger(EditBillNotificationController.class);

    @Getter
    @Setter
    private LinkedHashMap<String, String> invoiceTemplates = new LinkedHashMap<>();

    @Getter
    @Setter
    private LinkedHashMap<String, String> receiptTemplates = new LinkedHashMap<>();

    @Inject
    private TemplateService templateService;

    @Getter@Setter
    private String invoiceTemplateId;

    @Getter@Setter
    private Bill bill;

    @Inject
    private BillService billService;

    @Inject
    private XBillService xBillService;

    @Getter@Setter
    private String billId;

    @Getter@Setter
    private String receiptTemplateId;

    private Biller biller;

    @Inject
    private XUserService xUserService;

    public void initController(){

        Optional<Biller> foundBiller =  xUserService.isUserABiller(currentUser().getCurrentUserId());

        if(!foundBiller.isPresent()){
            LOGGER.error("invalid access user is not a biller");
            redirect("/");
            return;
        }

        if(StringUtils.isEmpty(billId)){
            LOGGER.error("invalid bill id");
            redirect("/");
            return;
        }

        Optional<Bill> foundBill =  billService.findByID(billId);

        if(!foundBill.isPresent()){
            LOGGER.error("invalid bill id");
            redirect("/");
            return;
        }

        bill = foundBill.get();
        biller = foundBiller.get();


        LOGGER.debug("about to init edit invoice templates");
        templateService.getRepository().getTemplateByType(AppConstant.TEMPLATE_TYPE.INVOICE,biller.getId())
                .forEach(template -> invoiceTemplates
                        .put(template.getName(), template.getId()));


        LOGGER.debug("about to find all the receipt templates assigned to biller");
        templateService.getRepository().getTemplateByType(AppConstant.TEMPLATE_TYPE.PAYMENT_RECEIPT, biller.getId())
                .forEach(template -> receiptTemplates.put(template.getName(), template.getId()));

        LOGGER.debug("init the selected invoice templates");

        invoiceTemplateId = (bill.getInvoiceTemplate() != null)? bill.getInvoiceTemplate().getId() : null;
        receiptTemplateId = (bill.getReceiptTemplate() != null)? bill.getReceiptTemplate().getId() : null;


    }


    public void updateBillNotificationTemplates(){

        LOGGER.debug("about to update bill notification templates");

        try{

            Optional<Bill> updated  = xBillService
                    .updateBillNotificationTemplates(bill.getId(), receiptTemplateId, invoiceTemplateId, currentUser());

            if(updated.isPresent()){

                //update the selected ids
                addInfoMessage("successfully updated templates");
            }else
            {
                addErrorMessage("unable to update notification templates at the moment");
            }

        }catch (Exception e){
            LOGGER.error(e.getMessage());
            addErrorMessage(e.getMessage());
        }
    }

}
