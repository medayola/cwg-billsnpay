package com.cwg.billsnpay.web.controller;

import com.cwg.billsnpay.domain.BillTransaction;
import com.cwg.billsnpay.domain.Biller;
import com.cwg.billsnpay.security.domain.XCurrentAppUserDto;
import com.cwg.billsnpay.service.main.XBillTransactionService;
import com.cwg.billsnpay.service.main.XUserService;
import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.inject.Inject;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 11 25,2016 3:13 PM
 */
@Component
@Scope("view")
public class DashboardController extends AbstractBaseBackingBean {


    private static final long serialVersionUID = -7674001307807632397L;

    private static Logger LOGGER = LoggerFactory.getLogger(DashboardController.class);

    @Getter@Setter
    private XCurrentAppUserDto xCurrentAppUserDto;


    @Inject
    private XBillTransactionService xBillTransactionService;

    @Setter@Getter
    private Biller biller;

    @Inject
    private XUserService xUserService;


    @Getter@Setter
    private long totalBillsSent;
    @Getter@Setter
    private long totalBillsNotPaid;
    @Getter@Setter
    private long totalBillsPaid;
    @Getter@Setter
    private BigDecimal totalPaidTransactionVolume;

    @Getter@Setter
    private int unpaidBillsCount;

    @Getter@Setter
    private boolean showLastLoginAlert;

    @Getter@Setter
    private boolean billerVerified;




    public String getLastLoginTime(){

        DateTimeFormatter format = DateTimeFormatter
                .ofPattern("MMM d yyyy  hh:mm a");

        if(currentUser().getLastLoginTime() != null){
            return currentUser().getLastLoginTime().format(format);

        }

        return ZonedDateTime.now().format(format);
    }


    private static String SESSION_KEY_HAS_SHOWN_LAST_LOGIN_STATUS = "session.key.has.shown.last.login.status";

    @PostConstruct
    public void init(){


    }

    public void bootstrapDashboard(){

        billerVerified = true;


        //for the login alert
        Object fromSession = getFromSession(SESSION_KEY_HAS_SHOWN_LAST_LOGIN_STATUS);

        if(fromSession == null){

            addToSession(SESSION_KEY_HAS_SHOWN_LAST_LOGIN_STATUS, true);
            showLastLoginAlert = true;

        }


        LOGGER.debug("about to initialize the dashboard page");

        xCurrentAppUserDto = currentUser();

        LOGGER.debug("found the current user {} ", xCurrentAppUserDto);

        LOGGER.debug("try and find if user is a biller");

        Optional<Biller> foundBiller = xUserService.isUserABiller(xCurrentAppUserDto.getCurrentUserId());

        if(foundBiller.isPresent()){
            LOGGER.debug("user is a biller running dashboard init");

            biller = foundBiller.get();

            billerVerified = biller.isVerified();

            if(biller.getBank() == null){

                LOGGER.error("no bank information redirecting to bank information screen ");
                redirect("/app/add-settlement-account.srf");
            }

            totalPaidTransactionVolume = xBillTransactionService
                    .getTotalPaidTransactionVolumeByBiller(foundBiller.get().getId());

            totalBillsNotPaid = xBillTransactionService.getUnPaidBillByBiller(foundBiller.get().getId());
            totalBillsPaid = xBillTransactionService.getPaidBillByBiller(foundBiller.get().getId());

            totalBillsSent = totalBillsPaid + totalBillsNotPaid;

            LOGGER.debug("totalbillsend {} ,  totalBillsPaid {} , totalBillsNotPaid {}",
                    totalBillsSent , totalBillsPaid , totalBillsNotPaid);


        }


        LOGGER.debug("about running normal customer dashboard");

            Optional<List<BillTransaction>> found =
                    xBillTransactionService.getUnPaidBillByUser(currentUser().getCurrentUserId());

            unpaidBillsCount = found.get().size();
            if(found.isPresent()){

                unpaidBillsCount = found.get().size();
                LOGGER.debug("unpaid Count is {} ", unpaidBillsCount);

            }else unpaidBillsCount = 0;

            LOGGER.debug("unpaidBillCount {} ", unpaidBillsCount);


    }

}
