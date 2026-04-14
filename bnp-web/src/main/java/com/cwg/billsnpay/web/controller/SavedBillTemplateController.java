package com.cwg.billsnpay.web.controller;

import com.cwg.billsnpay.domain.Bill;
import com.cwg.billsnpay.domain.Biller;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.service.main.XBillService;
import com.cwg.billsnpay.service.main.XBillTransactionService;
import com.cwg.billsnpay.service.main.XBillerService;
import com.cwg.billsnpay.service.main.XUserService;
import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.inject.Inject;
import java.util.List;
import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 11 21,2016 8:54 AM
 */

@PreAuthorize("hasRole('" + AppConstant.RoleConstant.ROLE_BILLER + "')")
@Component
@Scope("view")
public class SavedBillTemplateController extends AbstractBaseBackingBean {

    @Getter@Setter
    private List<Bill> savedBills;

    @Inject
    private XBillService xBillService;

    @Inject
    private XBillerService xBillerService;

    @Inject
    private XUserService xUserService;


    private Biller currentBiller;

    private static Logger LOGGER =
            LoggerFactory.getLogger(SavedBillTemplateController.class);

    @Inject
    private XBillTransactionService xBillTransactionService;


    @PostConstruct
    public void init(){

        LOGGER.debug("about to initialize SavedBillTemplateController");
        Optional<Biller> currentBiller =

                xUserService.getBillerAdminAssignedBiller(currentUser().getCurrentUserId());

        if(currentBiller.isPresent()){
           // LOGGER.debug("found biller id is {} ", currentBiller.get().getId());
            this.currentBiller = currentBiller.get();

            Optional<List<Bill>> optionalTemplates =
                    xBillerService.findBillTemplatesByBillerId(this.currentBiller);

            if(optionalTemplates.isPresent()){
                savedBills = optionalTemplates.get();
            }
        }
/*

        Object message = getFromSession(KEY_ALERT);

        if(message != null){
            GenericModalNotification notification = (GenericModalNotification) message;
            addSuccessMessage(notification.getStatusMessage());
        }
*/


    }


}
