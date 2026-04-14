package com.cwg.billsnpay.web.controller;

import com.cwg.billsnpay.domain.Bill;
import com.cwg.billsnpay.domain.BillDiscountSetting;
import com.cwg.billsnpay.domain.Charge;
import com.cwg.billsnpay.domain.Currency;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.domain.BillDto;
import com.cwg.billsnpay.service.gen.BillDiscountSettingService;
import com.cwg.billsnpay.service.gen.BillService;
import com.cwg.billsnpay.service.gen.CurrencyService;
import com.cwg.billsnpay.service.main.XBillService;
import com.cwg.billsnpay.service.main.XBillTransactionService;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.inject.Inject;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 9/8/17 12:58 PM
 * -------------------------------------------------------------
 */

@PreAuthorize("hasRole('" + AppConstant.RoleConstant.ROLE_SYS_ADMIN + "')")
@Component
@Scope("view")
@Data
public class BillCustomizationController extends AbstractBaseBackingBean  {

    private static final Logger LOGGER = LoggerFactory.getLogger(BillCustomizationController.class);

    @Inject
    private BillService billService;

    private List<BillDto> billList;

    private List<BillDto> filteredList;

    private BillDto selectedBill;

    @Inject
    private CurrencyService currencyService;

    private boolean commissionBased;

    private LinkedHashMap<String, String> sysRevenueTypes = new LinkedHashMap<>();

    private String newRevenueType;

    private BigDecimal revenueAmount;

    @Inject
    private XBillTransactionService xBillTransactionService;

    @Inject
    private XBillService xBillService;


    private BigDecimal discount;

    private BillDiscountSetting billDiscountSetting;

    private boolean isDiscountAvailable;

    @Inject
    private BillDiscountSettingService billDiscountSettingService;

    public void initController(){

        //TODO: change this to load using lazy model as this will grow in the future
        LOGGER.debug("about to find all bills created in the system");
        List<Bill> found = billService.findAll();
        billList = new ArrayList<>(billService.entities2DTOs(found));
        revenueAmount = new BigDecimal(0);

    }

    public void updateRevenueSetup(){

        LOGGER.debug("about to update revenue setup for the bill {} ", selectedBill.getId());

        if(revenueAmount == null || StringUtils.isEmpty(newRevenueType)){

            LOGGER.error("incomplete parameters");
            addErrorMessage("invalid settings, select a revenue strategy");
            return;

        }


        Optional<Bill> foundBill = billService.findByID(selectedBill.getId());

        if(foundBill.isPresent()){

            //validate revenue set up

            if(AppConstant.SysRevenueType.REVENUE_TYPE_COMMISSION.equalsIgnoreCase(newRevenueType)){

                if(revenueAmount.compareTo(new BigDecimal(100)) > 0){

                    addErrorMessage("invalid commission percentage");
                    return;
                }


            }


            //validate the discount percentage
            if(discount.compareTo(new BigDecimal(0)) > 0){

                LOGGER.debug("validating discount percentage as it was specified");

                if(discount.compareTo(revenueAmount) > 0){

                    LOGGER.error("discount can not be greater than the revenue amount");
                    addErrorMessage("discount can not be greater than the revenue amount");
                    return;
                }

            }



            try {


                LOGGER.debug("about to update the revenue strategy ");
                selectedBill = xBillService.updateBillRevenueStrategy(foundBill.get().getId(),
                        newRevenueType,
                        revenueAmount,
                        discount,
                        currentUser());

                LOGGER.debug("revenue strategy updated successfully ");
                addInfoMessage("revenue strategy for bill template updated successfully , effects will take place immediately");

                newRevenueType = null;
                revenueAmount = new BigDecimal(0);

            }catch (Exception e){

                LOGGER.error(e.getMessage());
                addErrorMessage(e.getMessage());
            }


        }else {

            addErrorMessage("Invalid bill template");
        }
    }


    public void initReveueSetup(){

        LOGGER.debug("about to init the revenue setup");

        Object fromSession = getFromSession("selectedBill");
        revenueAmount = new BigDecimal(0);
        Currency naira = currencyService.findByID(AppConstant.Currency.NAIRA).get();
        try{

            if(fromSession != null){

                selectedBill = (BillDto) fromSession;
                if(StringUtils.isEmpty(selectedBill.getId())){
                    redirect("/app/customization/templates.srf");
                }
                Optional<Bill> foundBill = billService.findByID(selectedBill.getId());
                if(!foundBill.isPresent()){
                    redirect("/app/customization/templates.srf");
                    return;
                }

                //check if the bill has a discount defined for it in the system
                List<BillDiscountSetting> billDiscountSettingList = billDiscountSettingService.getRepository()
                        .findActiveDiscountByBill(foundBill.get(), true);

                if(billDiscountSettingList.size() < 1){

                    discount = new BigDecimal(0);
                    isDiscountAvailable = false;

                }else{

                    LOGGER.debug("found an active discount setting for bill");
                    billDiscountSetting = billDiscountSettingList.get(0);
                    discount = billDiscountSettingList.get(0).getDiscountPercentage();
                    isDiscountAvailable = true;
                }

                if(AppConstant.SysRevenueType.REVENUE_TYPE_COMMISSION.equals(selectedBill.getSysRevenueTypeId())){

                    commissionBased = true;
                    selectedBill.setCommissionPercentage(xBillTransactionService.getBillCommissionPercentage(foundBill.get(), naira));


                }else {

                    Charge foundCharge =  xBillTransactionService.getBillConvenienceCharge(foundBill.get(), naira);
                    selectedBill.setConvenienceCharge(foundCharge.getAmount());

                    commissionBased = false;
                }

                sysRevenueTypes.put("Commission", AppConstant.SysRevenueType.REVENUE_TYPE_COMMISSION);
                sysRevenueTypes.put("Convenience Fee", AppConstant.SysRevenueType.REVENUE_TYPE_CONVENIENCE_FEE);


            }else{

                redirect("/app/customization/templates.srf");
            }
        }catch (Exception e){
            LOGGER.error(e.getMessage());
            redirect("/app/customization/templates.srf");
        }


    }

    public void setSelectedBill(BillDto billDto) throws Exception{

        LOGGER.debug("about to set selected bill to {} ", billDto);
        Currency defaultCurrency = currencyService.findByID(AppConstant.Currency.NAIRA)
                .orElseThrow(() -> new Exception("invalid currency"));

        Bill currentBill = billService.findByID(billDto.getId()).orElseThrow(() -> new
                Exception("invalid bill"));

        selectedBill = billDto;
        if(AppConstant.SysRevenueType.REVENUE_TYPE_CONVENIENCE_FEE.equals(selectedBill.getSysRevenueTypeId())){

            Charge charge =
                    xBillTransactionService.getBillConvenienceCharge(currentBill, defaultCurrency);

            selectedBill.setConvenienceCharge(charge.getAmount());
;
        }else if(AppConstant.SysRevenueType.REVENUE_TYPE_COMMISSION.equals(selectedBill.getSysRevenueTypeId())){

           selectedBill.setCommissionPercentage(xBillTransactionService.getBillCommissionPercentage(currentBill,
                   defaultCurrency));
        }

        addToSession("selectedBill",selectedBill);

        redirect("/app/customization/bill/bill-revenue-setup.srf");
        //calculate the current strategy
    }


}
