package com.cwg.billsnpay.web.controller;

import com.cwg.billsnpay.domain.Bill;
import com.cwg.billsnpay.domain.Currency;
import com.cwg.billsnpay.domain.DonationTemp;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.service.gen.BillService;
import com.cwg.billsnpay.service.gen.CurrencyService;
import com.cwg.billsnpay.service.gen.DonationTempService;
import com.cwg.billsnpay.service.main.XUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.faces.context.FacesContext;
import javax.inject.Inject;
import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 4/19/17 9:31 AM
 */
@Component
@Scope("view")
public class DonationBtnSubmitController extends AbstractBaseBackingBean {

    private static Logger LOGGER =
            LoggerFactory.getLogger(DonationBtnSubmitController.class);

    @Inject
    private DonationTempService donationTempService;

    @Inject
    private BillService billService;

    @Inject
    private XUserService xUserService;

    @Inject
    private CurrencyService currencyService;


    public void processDonationRequest(){

        LOGGER.debug("about to process the btn submit request");

        FacesContext facesContext = FacesContext.getCurrentInstance();
        Map<String, String> parameterMap = facesContext.getExternalContext().getRequestParameterMap();


        //extract all the submitted params
        try{

            BigDecimal amount = new BigDecimal(parameterMap.get("amount"));
            String firstName = parameterMap.get("firstName");
            String lastName = parameterMap.get("lastName");
            String email = parameterMap.get("email");
            String phoneNumber = parameterMap.get("phoneNumber");
            String targetId = parameterMap.get("targetId");
            String currencyId = parameterMap.get("currencyId");
            //TODO: use this to reference the donation and know where he is coming from
            String referenceId = parameterMap.get("referenceId");

            if(amount == null || phoneNumber == null || targetId == null){
                LOGGER.error("invalid request");
                redirect("/app/make-a-donation.srf");
            }

            if(amount.compareTo(BigDecimal.ZERO) < 1){

                LOGGER.error("invalid amount submitted {} ", amount);
                redirect("/app/make-a-donation.srf");
            }

            LOGGER.debug("about to make a donation ");


            Optional<Bill> foundBill  =
                    billService.findByID(targetId);

            if(!foundBill.isPresent()){
                LOGGER.error("Invalid donation target {} ", targetId);
                redirect("/app/make-a-donation.srf");
            }

            Currency currency;

            if(StringUtils.isEmpty(currencyId)){

                currency = currencyService.findByID(AppConstant.Currency.NAIRA).get();

            }else{

                currency = currencyService.findByID(currencyId).get();
            }

            DonationTemp donationTemp =
                    donationTempService.saveNew(DonationTemp.builder()
                            .email(email)
                            .bill(foundBill.get())
                            .numberOfDonationsPledged(0)
                            .referrerId(referenceId)
                            .donationAmount(amount)
                            .phoneNumber(phoneNumber)
                            .currency(currency)
                            //recurrent can not happen from short cut button
                            .recurrentFlag(AppConstant.Flag.NO)
                            .recurrentFrequency(null)
                            .firstName(firstName)
                            .lastName(lastName)
                            .status(AppConstant.NEW_ENTITY)
                            .build(),
                    xUserService.getSystemAsCurrentLoggedInUser());

            if(donationTemp != null){

                redirect("/app/pay.srf?requestId="+donationTemp.getId());
            }else{
                LOGGER.error("unable to create donation at the moment");
                addErrorMessage("Unable to make donations at the moment");
            }


        }catch (Exception e){
            LOGGER.error(e.getMessage());
            redirect("/app/make-a-donation.srf");
        }


    }

}
