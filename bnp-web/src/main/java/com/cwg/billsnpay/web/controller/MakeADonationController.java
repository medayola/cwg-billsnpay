package com.cwg.billsnpay.web.controller;

import com.cwg.billsnpay.domain.*;
import com.cwg.billsnpay.domain.Currency;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.service.CustomDonationBillDto;
import com.cwg.billsnpay.dto.service.MakeADonationDto;
import com.cwg.billsnpay.service.gen.*;
import com.cwg.billsnpay.service.main.XBillService;
import com.cwg.billsnpay.service.main.XBillTransactionService;
import com.cwg.billsnpay.service.main.XUserService;
import lombok.Getter;
import lombok.Setter;
import org.primefaces.context.RequestContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import javax.inject.Inject;
import java.math.BigDecimal;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 02 28,2017 11:48 AM
 */

@Component
@Scope("view")
public class MakeADonationController extends AbstractBaseBackingBean  {

    private static Logger LOGGER = LoggerFactory.getLogger(MakeADonationController.class);

    @Inject private DonationTempService donationTempService;

    @Getter@Setter
    private String targetId;

    @Getter@Setter
    private Date redemptionDate;

    @Getter@Setter
    private String referrerId;

    @Getter@Setter
    private boolean directMode;


    @Getter@Setter
    private String billerId;

    @Getter@Setter
    private MakeADonationDto makeADonationDto;

    @Inject  private BillService billService;

    @Inject private BillerService billerService;

    @Inject private XBillService xBillService;

    @Inject private BillerBackdropService billerBackdropService;

    @Getter@Setter
    private String defaultBillerBackdrop;


    @Getter@Setter
    private String selectedCurrency;

    @Getter@Setter
    private LinkedHashMap<String, String> foundCurrencies = new LinkedHashMap<>();

    @Getter@Setter
    private LinkedHashMap<String, String> foundDonations = new LinkedHashMap<>();

    @Getter@Setter
    private LinkedHashMap<String, String> foundFoundations = new LinkedHashMap<>();

    @Getter@Setter
    private List<Biller> foundations = new ArrayList<>();


    @Inject
    private CurrencyService currencyService;

    @Getter@Setter
    private Biller selectedFoundation;

    @Getter@Setter
    private String selectedFoundationId;

    @Inject  private XUserService xUserService;

    @Getter@Setter
    private boolean showNumberOfPledgeField;

    @Getter@Setter
    private String selectedDonation;


    @Getter@Setter
    private List<Bill> donationBills;

    @Inject
    private XBillTransactionService xBillTransactionService;

    @Getter@Setter
    private String donationUrl;


    @Getter@Setter
    private CustomDonationBillDto customDonationBillDto;

    private List<BillerBackdrop> foundBackDrops;

    @Getter@Setter
    private boolean showThanksForDonationScreen;

    private String selectedTargetId;

    int currentImageIndex = 0;

    public void changeBg(){

        try{
            if(foundBackDrops != null ){

                if(foundBackDrops.size() > 0){

                    currentImageIndex ++;
                    if(currentImageIndex >= foundBackDrops.size()){
                        //reset the current image index since the last one was shown
                        currentImageIndex = 0;
                    }

                    String bg =  "/biller-logo/"+ foundBackDrops.get(currentImageIndex)
                            .getAppFilePath().getFileName() + "." +  foundBackDrops.get(currentImageIndex)
                            .getAppFilePath().getFileType();


                    RequestContext.getCurrentInstance()
                            .execute("changeBg("+"'url("+bg+")'"+")");
                }

            }


        }catch (Exception e){
            LOGGER.error(e.getMessage());
        }

    }
    
    public void getFoundationCreatedDonations(){

        LOGGER.debug("selected foundation id {} ", selectedFoundationId);
        if(selectedFoundationId == null){

            LOGGER.debug("invalid foundation id selected");
            return;
        }

        Optional<Biller>foundBiller = billerService.findByID(selectedFoundationId);

        if(!foundBiller.isPresent()){
            LOGGER.debug("could not find selected foundation");
            return;
        }

        LOGGER.debug("about to look for all backdrops");

        //clear list first
        foundBackDrops = new ArrayList<>();

        if(foundBiller.isPresent()){



                foundBackDrops =
                        billerBackdropService.getRepository()
                                .findBackDropsByBillerID(foundBiller.get().getId());
                //get foundation created donations

            if(foundBackDrops.size() > 0){
                defaultBillerBackdrop =  "/biller-logo/"+ foundBackDrops.get(0)
                        .getAppFilePath().getFileName() + "." +  foundBackDrops.get(0)
                        .getAppFilePath().getFileType();
            }else{
                defaultBillerBackdrop = "";

            }

        }


        //reset the current image index
        currentImageIndex = 0;

        RequestContext.getCurrentInstance()
                .execute("changeBg("+"'url("+defaultBillerBackdrop+")'"+")");

        selectedFoundation  = foundBiller.get();

        LOGGER.debug("about to get all bills attached to the selected foundation");

        foundDonations = new LinkedHashMap<>();

        if(selectedFoundation != null){
            Optional<List<Bill>>
            bills  =
                    billService.getRepository().findBillByBillerId(selectedFoundation);

            if(bills.isPresent()){
                donationBills = bills.get();
                LOGGER.debug("found a total of {} bills ", donationBills.size());
                //set up the menu
                int count = 0;
                for (Bill bill : donationBills){
                    foundDonations.put(bill.getName(), bill.getId());
                    if(count == 0){
                        customDonationBillDto = xBillService.bill2DonationDto(bill);
                        makeADonationDto.setBillId(customDonationBillDto.getBillId());
                    }
                    count++;
                }
            }

            onDonationTargetSelection();

        }

    }

    public void onDonationTargetSelection(){

        if(makeADonationDto.getBillId() == null){

            LOGGER.error("dont know how this happened selected bill is null");
            return;
        }

        LOGGER.debug("selected the following donation target {} {} ", makeADonationDto.getBillId());

        LOGGER.debug("about finding the bill id from the list of size {} ", donationBills.size());
        Optional<Bill> foundBill =
                billService.findByID(makeADonationDto.getBillId());


        LOGGER.debug("found a donation {} ", makeADonationDto.getBillId());
        customDonationBillDto = xBillService.bill2DonationDto(foundBill.get());

        LOGGER.debug("number of donations made so far {} ", customDonationBillDto.getTotalNumberOfDonations());

        selectedTargetId = makeADonationDto.getBillId();

        //clear list just in case
        foundBackDrops = new ArrayList<>();

        foundBackDrops =
                billerBackdropService.getRepository()
                        .findBackDropsByBillerID(foundBill.get().getBiller().getId());
        //get foundation created donations

        if(foundBackDrops.size() > 0){
            defaultBillerBackdrop =  "/biller-logo/"+ foundBackDrops.get(0)
                    .getAppFilePath().getFileName() + "." +  foundBackDrops.get(0)
                    .getAppFilePath().getFileType();
        }else{
            defaultBillerBackdrop = "";

        }

        //reset the current image index
        currentImageIndex = 0;

        RequestContext.getCurrentInstance()
                .execute("changeBg("+"'url("+defaultBillerBackdrop+")'"+")");

        selectedFoundation  = foundBill.get().getBiller();


    }

    public void showPledgeModal(){

        LOGGER.debug("Show pledge modal");

        LOGGER.debug("make {} ", makeADonationDto);


        selectedTargetId = makeADonationDto.getBillId();

        //perform part validation before opening modal

        if(AppConstant.Frequency.MONTHLY.equals(makeADonationDto.getRecurrentFrequency()) && makeADonationDto.getNumberOfPayments() < 2){
            addErrorMessage("Number of payments can not be less than 1");
            LOGGER.error("Number of payments must be greater than 1");
            return;
        }

        LOGGER.debug("save pledge info in session");
        Optional<Bill> found =
                billService.findByID(makeADonationDto.getBillId());

        if(found.isPresent()){
            LOGGER.error("found is {} ", found.get().getName());
        }
        addToSession("pledge", makeADonationDto);
        LOGGER.error("saved id is {}", makeADonationDto.getBillId());
        addToSession("selectedId", makeADonationDto.getBillId());

        RequestContext.getCurrentInstance().execute("showPledgeModal()");
    }

    public void pledge(){
        LOGGER.debug("about to make a pledge");

        LOGGER.debug("get pledge info from session");
        //very risky
        MakeADonationDto makeADonationDto = (MakeADonationDto)getFromSession("pledge");

        String selectedId = (String) getFromSession("selectedId");

        LOGGER.debug("got this from session {} ", makeADonationDto);
        LOGGER.debug("pledge Date is {} ", redemptionDate);

        LOGGER.debug("selectedTargetId {} , {} ", selectedId, makeADonationDto.getBillId());
        Optional<Bill> foundBill  =
                billService.findByID(selectedId);



        if(!foundBill.isPresent()){
            addErrorMessage("unable to make donation at the moment");
            LOGGER.error("bill id not found in database");
            return;
        }

        LOGGER.error("final about to be saved is {} ", foundBill.get().getName());


        /*if(foundBill.isPresent()){
            LOGGER.debug("pledge donation bill found");
            LOGGER.error(foundBill.get().getName());
            return;
        }*/

        //search for currency use naira as a default if it is null
        Optional<Currency> selectedCurrency = currencyService.findByID((makeADonationDto.getCurrencyId() != null)? makeADonationDto.getCurrencyId() : AppConstant.Currency.NAIRA );

        DonationTemp donationTemp = DonationTemp.builder()
                .email(makeADonationDto.getEmail())
                .bill(foundBill.get())
                .numberOfDonationsPledged(makeADonationDto.getNumberOfPayments())
                .donationAmount(makeADonationDto.getAmount())
                .phoneNumber(makeADonationDto.getPhoneNumber())
                .currency((selectedCurrency.isPresent())? selectedCurrency.get() : null)
                .recurrentFlag((AppConstant.Frequency.MONTHLY.equals(makeADonationDto.getRecurrentFrequency()) ? AppConstant.Flag.YES : AppConstant.Flag.NO))
                .recurrentFrequency((AppConstant.Frequency.MONTHLY.equals(makeADonationDto.getRecurrentFrequency())?
                        makeADonationDto.getRecurrentFrequency() : null))
                .firstName(makeADonationDto.getFirstName())
                .referrerId(makeADonationDto.getReferrerID())
                .status(AppConstant.NEW_ENTITY)
                .lastName(makeADonationDto.getLastName())
                .build();


        LOGGER.debug("donation temp {} ", donationTemp.getId());

        Optional<UserDonorPledge> saved = xBillTransactionService
                .createSingleDonationPledge(donationTemp ,
                        ZonedDateTime.ofInstant(redemptionDate.toInstant(),
                        ZoneId.systemDefault()), currentUser());

        addToSession(MAKE_A_DONATION_DTO_KEY, makeADonationDto);

        if(!saved.isPresent()){
            addErrorMessage("unable to make donation at the moment");
            return;
        }


        showThanksForDonationScreen = true;
    }

    public void makeDonation(){

        LOGGER.debug("about to make donation with the following request {} ", makeADonationDto);

        LOGGER.debug("first create a temporary donation");

        LOGGER.debug("current url {} ", donationUrl);
        addToSession(RETURL_URL_KEY, donationUrl);
        try{

            Optional<Bill> foundBill  =
                    billService.findByID(makeADonationDto.getBillId());

            if(!foundBill.isPresent()){
                addErrorMessage("unable to make donation at the moment");
                LOGGER.error("bill id not found in database");
                return;
            }

            if(AppConstant.Frequency.MONTHLY
                    .equals(makeADonationDto.getRecurrentFrequency()) && makeADonationDto.getNumberOfPayments() < 2){
                addErrorMessage("Number of payments can not be less than 1");
                LOGGER.error("Number of payments must be greater than 1");
                return;
            }

            //search for currency use naira as a default if it is null
            Optional<Currency> selectedCurrency = currencyService.findByID((makeADonationDto.getCurrencyId() != null)? makeADonationDto.getCurrencyId() : AppConstant.Currency.NAIRA );


            //create a temp donation
            DonationTemp donationTemp = donationTempService.saveNew(DonationTemp.builder()
                    .email(makeADonationDto.getEmail())
                    .bill(foundBill.get())
                    .numberOfDonationsPledged(makeADonationDto.getNumberOfPayments())
                    .donationAmount(makeADonationDto.getAmount())
                    .phoneNumber(makeADonationDto.getPhoneNumber())
                    .currency((selectedCurrency.isPresent())? selectedCurrency.get() : null)
                    .recurrentFlag((AppConstant.Frequency.MONTHLY.equals(makeADonationDto.getRecurrentFrequency()) ? AppConstant.Flag.YES : AppConstant.Flag.NO))
                    .recurrentFrequency((AppConstant.Frequency.MONTHLY.equals(makeADonationDto.getRecurrentFrequency())?
                            makeADonationDto.getRecurrentFrequency() : null))
                    .firstName(makeADonationDto.getFirstName())
                    .referrerId(makeADonationDto.getReferrerID())
                    .lastName(makeADonationDto.getLastName())
                    .status(AppConstant.NEW_ENTITY)
                    .build(),
                    xUserService.getSystemAsCurrentLoggedInUser());

            //send temp donation id to the payment page
            if(donationTemp != null){

                addToSession(MAKE_A_DONATION_DTO_KEY, makeADonationDto);
                redirect("/app/pay.srf?requestId="+donationTemp.getId());

            }else{
                LOGGER.error("unable to create donation at the moment");
                addErrorMessage("Unable to make donations at the moment");
            }

        }catch (Exception e){
            LOGGER.error(e.getMessage());
            addErrorMessage("Unable to make donations at the moment");
        }

    }

    public void updateForm(){
        LOGGER.debug("changed flag is {} ", makeADonationDto.getRecurrentFrequency());

        if(AppConstant.Frequency.MONTHLY.equals(makeADonationDto.getRecurrentFrequency())){
            showNumberOfPledgeField = true;

        }else{
            showNumberOfPledgeField = false;
        }
    }

    public void onDateSelected(){
        LOGGER.debug("on date selected has been selected {} ", redemptionDate);
    }
    /**
     * use this when the user uses a direct link to connect
     * i.e he uses a share link to connect to the donation controller
     *
     */
    public void initMakeDirectDonation(Bill bill){

        //set the bill id
        makeADonationDto.setBillId(bill.getId());
        customDonationBillDto = xBillService.bill2DonationDto(bill);
        makeADonationDto.setReferrerID(referrerId);

        initForm();
    }

    public void initForm(){

        //check if anything is already stored in session
        Object fromSession = getFromSession(MAKE_A_DONATION_DTO_KEY);
        MakeADonationDto sessionStored = null;

        if(fromSession != null){
            sessionStored = (MakeADonationDto)fromSession;
            LOGGER.debug("stored in session is {} ", sessionStored);
        }

        if(sessionStored == null){
            if(makeADonationDto == null){
                makeADonationDto = MakeADonationDto.builder().build();
            }

            if(currentUser() != null){

                Optional<AppUserDetail> appUserDetail =
                        xUserService.findByUserId(currentUser().getCurrentUserId());

                if(appUserDetail.isPresent()){

                    makeADonationDto.setPhoneNumber(appUserDetail.get().getPhoneNumber());
                    makeADonationDto.setEmail(appUserDetail.get().getAppUser().getEmail());
                    makeADonationDto.setFirstName(appUserDetail.get().getFirstName());
                    makeADonationDto.setLastName(appUserDetail.get().getLastName());

                }
            }
        }else{
            LOGGER.debug("session stored is not null");
            makeADonationDto.setPhoneNumber(sessionStored.getPhoneNumber());
            makeADonationDto.setEmail(sessionStored.getEmail());
            makeADonationDto.setFirstName(sessionStored.getFirstName());
            makeADonationDto.setLastName(sessionStored.getLastName());

            LOGGER.debug("inited make dto {} ", makeADonationDto);

        }

    }

    public void initMakeADonationController(){


        LOGGER.debug("about to init make a donation controller");

        showThanksForDonationScreen = false;
        donationUrl = getCurrentUrl();

        List<Currency> currencies = currencyService.findAll();

        currencies.stream().forEach(currency ->
                foundCurrencies.put(currency.getCode() + " (" +currency.getSymbol()+ ")",
                        currency.getId()));


        if(makeADonationDto == null){

            LOGGER.error("make a donation is null");
            makeADonationDto = MakeADonationDto.builder()
                    .amount(new BigDecimal(1000))
                    //set the naira as the default currency
                    .currencyId(AppConstant.Currency.NAIRA)
                    .recurrentFrequency('N')
                    .build();
            showNumberOfPledgeField = false;
        }else LOGGER.error("make a donation is not null");

        redemptionDate = new Date();

        if(billerId != null){

            donationUrl = donationUrl + "?billerId=" + billerId;

            Optional<Biller> biller = billerService.findByID(billerId);

            if(biller.isPresent()){

                if(biller.get().getBillerType().getId().equals(AppConstant.BillerType.NGO)){

                    foundations.add(biller.get());
                    foundFoundations.put(biller.get().getName(), biller.get().getId());
                    selectedFoundationId = biller.get().getId();


                    LOGGER.debug("This is the default {}  " ,defaultBillerBackdrop);
                    getFoundationCreatedDonations();

                    return;
                }

            }
        }


        if(targetId != null){

            if(donationUrl.contains("?")){
                donationUrl = donationUrl + "&";
            }else{
                donationUrl = donationUrl + "?";
            }

            donationUrl = donationUrl + "targetId="+targetId;

            Optional<Bill> found = billService.findByID(targetId);
            if(found.isPresent()){
                LOGGER.debug("found a direct donation target, building specific form");
                //no need to build drop down as the user used a direct link to come here
                initMakeDirectDonation(found.get());
                directMode = true;
                return;
            }
        }


        if(referrerId != null){

            if(donationUrl.contains("?")){
                donationUrl = donationUrl + "&";
            }else {

                donationUrl = donationUrl + "?";
            }

            donationUrl = donationUrl + "referrerId="+referrerId;
        }


        foundations  = billerService.getRepository().findBillerByType(AppConstant.BillerType.NGO);
        //get all donations bill in the system
        int count = 0;
        if(foundations.size() < 1){
            redirect("/");
            addErrorMessage("Cannot load donation controller at the moment");
        }


        for(Biller biller : foundations){
            foundFoundations.put(biller.getName(), biller.getId());
            if(count == 0){
                selectedFoundationId = biller.getId();
            }
            count ++;
        }

        initForm();
        //get foundation created donations
        getFoundationCreatedDonations();


        if(makeADonationDto.getBillId() == null){

            if(donationBills.size() > 0){
                makeADonationDto.setBillId(donationBills.get(0).getId());
            }
        }
    }


}
