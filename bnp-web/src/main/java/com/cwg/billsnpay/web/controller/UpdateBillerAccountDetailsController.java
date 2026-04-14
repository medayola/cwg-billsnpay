package com.cwg.billsnpay.web.controller;

import com.cwg.billsnpay.domain.Bank;
import com.cwg.billsnpay.domain.Biller;
import com.cwg.billsnpay.service.gen.BankService;
import com.cwg.billsnpay.service.main.XBillerService;
import com.cwg.billsnpay.service.main.XUserService;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import javax.inject.Inject;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 8/31/17 9:36 AM
 */

@Component
@Scope("view")
@Data
public class UpdateBillerAccountDetailsController extends AbstractBaseBackingBean {


    private static final Logger LOGGER = LoggerFactory.getLogger(UpdateBillerAccountDetailsController.class);

    private String accountNumber;

    private String accountName;

    private LinkedHashMap<String, String> bankList = new LinkedHashMap<>();

    @Inject
    private XBillerService xBillerService;

    @Inject
    private BankService bankService;

    private String selectedBankId;

    @Inject
    private XUserService xUserService;

    public void updateSettlementAccount(){

        LOGGER.debug("about to  update settlement account");

        try{

            Optional<Biller> billerOptional =
                    xUserService.isUserABiller(currentUser().getCurrentUserId());

            if(!billerOptional.isPresent()){
                redirect("/");
            }

            Optional<Biller> updatedBiller = xBillerService.updateBillerSettlementAccount(selectedBankId,
                    accountNumber,
                    accountName,
                    billerOptional.get(),
                    currentUser());

            if(updatedBiller.isPresent()){

                LOGGER.debug("finished updating biller settlement account information");
                redirect("/app/dashboard.srf");

            }else{

                addErrorMessage("cannot update account at the moment");
            }

        }catch (Exception e){
            LOGGER.error(e.getMessage());
            LOGGER.error("unable to update settlement account");
            addErrorMessage("unable to update settlement account information");
        }
    }

    public void initUpdateAccountDetails(){
        LOGGER.debug("update biller account details controller");


        List<Bank> foundBanks = bankService.findAll();

        LOGGER.debug("found a total of {} bank(s)", foundBanks.size());
        foundBanks.forEach(bank -> {
            bankList.put(bank.getName(), bank.getId());
        });


    }
}
