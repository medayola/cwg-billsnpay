package com.cwg.billsnpay.web.controller;

import com.cwg.billsnpay.domain.Biller;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.domain.BillTransactionDto;
import com.cwg.billsnpay.service.gen.BillTransactionService;
import com.cwg.billsnpay.service.main.XBillTransactionService;
import com.cwg.billsnpay.service.main.XBillerServiceService;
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
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 11/19/17 8:05 AM
 * -------------------------------------------------------------
 */
@PreAuthorize("hasRole('" + AppConstant.RoleConstant.ROLE_BILLER + "')")
@Component
@Scope("view")
public class ServiceReportController extends AbstractBaseBackingBean {


    public static Logger LOGGER = LoggerFactory.getLogger(ServiceReportController.class);

    @Inject
    private BillTransactionService billTransactionService;

    @Getter@Setter
    private List<BillTransactionDto> billTransactionDtoList;

    @Getter@Setter
    private List<BillTransactionDto> foundTransactions;

    @Getter@Setter
    private List<BillTransactionDto> filteredTransactions;

    @Inject
    private XBillTransactionService xBillTransactionService;


    @Inject
    private XBillerServiceService xService;

    @Getter@Setter
    private Biller currentBiller;

    @Inject
    private XUserService xUserService;

    private Biller getBiller() {

        if (currentBiller == null) {


            Optional<Biller> billerOptional =
                    xUserService.getBillerAdminAssignedBiller(currentUser().getCurrentUserId());

            if (billerOptional.isPresent()) {

                LOGGER.debug("found the biller that was returned");
                currentBiller = billerOptional.get();
            }

        }

        LOGGER.debug("returning biller to calling method");
        return currentBiller;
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


    public void initPendingRequests(){

        //get all pending requests
        LOGGER.debug("about to init pending requests");
        getBiller();

        //find all service bills

       this.foundTransactions = xBillTransactionService.getAllPaidUnfufilledServiceRequests(currentBiller);


    }

    public void processAllBillerPendingServiceRequests(){

        try{
            LOGGER.debug("about to process biller pending transaction");
            xBillTransactionService.processAllBillPendingServiceTransactions(currentBiller, currentUser());
            foundTransactions = new ArrayList<>();
            addSuccessMessage("transactions have been queued for processing");

        }catch (Exception e){

            LOGGER.error(e.getMessage());
            addErrorMessage("unable to process at the moment");
        }
    }

}
