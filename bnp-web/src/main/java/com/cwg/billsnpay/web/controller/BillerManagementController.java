package com.cwg.billsnpay.web.controller;

import com.cwg.billsnpay.domain.*;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.domain.xtras.ID;
import com.cwg.billsnpay.dto.service.BillerConsumerUserAccountDto;
import com.cwg.billsnpay.service.gen.*;
import com.cwg.billsnpay.service.main.XBillerService;
import com.cwg.billsnpay.service.main.XUserService;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.io.FilenameUtils;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.UploadedFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 01 31,2017 8:35 AM
 */

@PreAuthorize("hasRole('" + AppConstant.RoleConstant.ROLE_VIEW_BILLERS + "')")
@Component
@Scope("view")
public class BillerManagementController extends AbstractBaseBackingBean {

    private static Logger LOGGER = LoggerFactory.getLogger(BillerManagementController.class);

    @Inject
    private XBillerService xBillerService;

    @Getter@Setter
    private String selectedCountryId;

    @Getter@Setter
    private BillerConsumerUserAccountDto billerToCreate;

    @Inject
    private SettlementStrategyService settlementStrategyService;

    @Getter@Setter
    private List<Biller> billers;

    @Getter@Setter
    private List<Biller> filteredBillers;

    @Inject
    private BillerService billerService;

    @Inject
    private BankService bankService;

    @Inject
    private XUserService xUserService;

    @Getter@Setter
    private LinkedHashMap<String, String> bankList = new LinkedHashMap<>();

    @Inject
    private AppStateProvinceService appStateProvinceService;

    @Getter@Setter
    private LinkedHashMap<String, String> billerTypeList = new LinkedHashMap<>();

    @Getter@Setter
    private LinkedHashMap<String, String> settlementStrategyList = new LinkedHashMap<>();

    @Getter@Setter
    private LinkedHashMap<String, String> appStateProvinceList = new LinkedHashMap<>();

    @Getter@Setter
    private LinkedHashMap<String, String> appCountryList = new LinkedHashMap<>();

    @Getter@Setter
    private LinkedHashMap<String, String> appLgaList = new LinkedHashMap<>();

    @Getter@Setter
    private String selectedAppStateProvinceId;

    @Getter@Setter
    private String selectedAppLgaId;

    @Getter@Setter
    private String selectedBankId;

    @Getter@Setter
    private String selectedSettlementStrategyId;

    @Inject
    private AppCountryService appCountryService;

    @Inject
    private AppLgaService appLgaService;

    @Inject
    private BillerTypeService billerTypeService;

    @Getter@Setter
    private UploadedFile uploadedFile;

    @Value("${biller.image.file.path}")
    private String billerImageUploadPath;

    @Getter@Setter
    private String selectedBillerTypeId;


    @Getter@Setter
    private String selectedBillerId;

    @Inject
    private AppFilePathService appFilePathService;
    @Getter@Setter
    private Biller biller;

    @Getter@Setter
    private List<String> images;
    @Getter@Setter
    private List<BillerBackdrop> billerBackdrops;

    @Inject
    private BillerBackdropService billerBackdropService;

    @Getter@Setter
    private boolean bankInformationExists;


    public void verifyBiller(){
        LOGGER.debug("about to verify biller");

        try{

            if(biller != null){

                LOGGER.debug("about to update the biller to verified");

                biller.setVerified(true);
                billerService.saveUpdate(biller, currentUser());

                LOGGER.debug("finished updating the biller to verified");

            }


        }catch (Exception e){

            LOGGER.error(e.getMessage());
            addErrorMessage("unable to verify biller at the momment");
        }
    }

    public void initEdit(){

        if(selectedBillerId == null){

            redirect("/");
            return;
        }

       Optional<Biller> foundBiller =
               billerService.findByID(selectedBillerId);

        if(foundBiller.isPresent()){

            biller = foundBiller.get();
            //find all existing biller backdrops
            billerBackdrops =
                    billerBackdropService.getRepository()
                            .findBackDropsByBillerID(selectedBillerId);

            images = new ArrayList<>();
            billerBackdrops.stream().forEach(billerBackdrop -> images.add(billerBackdrop.getImage()));
            LOGGER.debug("size backdrops is {} ", billerBackdrops.size());

            if(biller.getBank() != null){

                bankInformationExists = true;

            }else bankInformationExists = false;

        }else {

            redirect("/");
            return;
        }

    }

    public void handleBillerBackDropUpload(FileUploadEvent event){


        LOGGER.debug("finished uploading the file {} ", event.getFile().getFileName());

        UploadedFile uploadedFile = event.getFile();

        try{
            InputStream input = uploadedFile.getInputstream();
            Path folder = Paths.get(billerImageUploadPath);

            String filename = "target_image_" + ID.generateRandomCharacters(8);
            String extension = FilenameUtils.getExtension(uploadedFile.getFileName());
            Path file = Files.createTempFile(folder, filename, "." + extension);

            Files.copy(input, file, StandardCopyOption.REPLACE_EXISTING);

            filename = FilenameUtils.getBaseName(file.getFileName().toString());

            LOGGER.debug("filename generated is {} ", filename);
            LOGGER.debug("extension generated is {} ", extension);

            AppFilePath appFilePath =
                    AppFilePath.builder().fileName(filename)
                            .fileType(extension).status(AppConstant.NEW_ENTITY)
                            .build();

            appFilePath = appFilePathService.saveNew(appFilePath, currentUser());


            //next save the biller record with the new file back drop

            BillerBackdrop saved = billerBackdropService.saveNew(BillerBackdrop.builder()
                    .appFilePath(appFilePath)
                    .biller(biller)
                    .status(AppConstant.NEW_ENTITY)
                    .build(),
                    currentUser());

            //add the newly saved backdrop to the rest
            if(billerBackdrops == null){
                billerBackdrops = new ArrayList<>();
            }

            billerBackdrops.add(saved);

            FacesMessage message = new FacesMessage("Succesful", event.getFile().getFileName() + " is uploaded.");
            FacesContext.getCurrentInstance().addMessage(null, message);

        }catch (Exception e){


            FacesMessage message = new FacesMessage("Error uploading backdrop image");
            FacesContext.getCurrentInstance().addMessage(null, message);

            LOGGER.error(e.getMessage());
        }



    }


    @PreAuthorize("hasRole('" + AppConstant.RoleConstant.ROLE_CREATE_BILLER + "')")
    public void createBiller(){

        LOGGER.debug("about to create biller {} ", billerToCreate);

        //validate the email has not been choosen before
        AppUser appUser =
                xUserService.findByEmailOrPhoneNumber(billerToCreate.getEmail());

        if(appUser != null){
            LOGGER.error("email and phone number already exists ");
            addErrorMessage(" already registered, " +billerToCreate.getEmail()+"please use another email");
            return;
        }

        appUser =
                xUserService.findByEmailOrPhoneNumber(billerToCreate.getPhoneNumber());

        if(appUser != null){
            LOGGER.error("email and phone number already exists ");
            addErrorMessage(" already registered " +billerToCreate.getPhoneNumber()+", please use another phone number");
            return;
        }




        Pattern p = Pattern.compile("[^a-z0-9 ]", Pattern.CASE_INSENSITIVE);
        Matcher m = p.matcher(billerToCreate.getSenderId());

        if(m.find()){
            LOGGER.error("invalid sender id");
            addErrorMessage("Sender id cannot contain special characters");
            return;
        }

        //check to see if the biller logo was uploaded successfully


        if(uploadedFile == null){
            LOGGER.error("no logo has been uploaded");
            addErrorMessage("Please upload the biller logo");
            return;
        }

        if(selectedBillerTypeId == null){

            LOGGER.error("biller type is null");
            addErrorMessage("Please select a biller type");
            return;
        }

        if(selectedBillerTypeId.trim().equals("")){

            LOGGER.error("biller type is null");
            addErrorMessage("Please select a biller type");
            return;
        }

        //copy logo to user location
        try{
            InputStream input = uploadedFile.getInputstream();
            Path folder = Paths.get(billerImageUploadPath);

            String filename = "logo";
            String extension = FilenameUtils.getExtension(uploadedFile.getFileName());
            Path file = Files.createTempFile(folder, filename, "." + extension);

            Files.copy(input, file, StandardCopyOption.REPLACE_EXISTING);

            filename = FilenameUtils.getBaseName(file.getFileName().toString());

            LOGGER.debug("filename generated is {} ", filename);
            LOGGER.debug("extension generated is {} ", extension);

            //update the request with entered parameters
            billerToCreate.setFileName(filename);
            billerToCreate.setFileType(extension);
            billerToCreate.setBankId(selectedBankId);
            billerToCreate.setBillerType(selectedBillerTypeId);
            //default password doesnt matter
            billerToCreate.setPassword(ID.generateRandomCharacters(8));
            billerToCreate.setLgaId(selectedAppLgaId);
            billerToCreate.setSettlementStrategyId(selectedSettlementStrategyId);
            billerToCreate.setStateId(selectedAppStateProvinceId);

            LOGGER.debug("about to create biller with the following {} ", billerToCreate);

            try {
                Optional<Biller> createdBiller =
                        xBillerService.createBiller(billerToCreate, currentUser());

                if(!createdBiller.isPresent()){

                    addErrorMessage("Unable to Create Biller at the moment");
                    return;
                }


                addSuccessMessage("successfully created biller");

                redirect("/app/admin/user/biller/list.srf");

            }catch (Exception e){
                e.printStackTrace();
                LOGGER.error(e.getMessage());
                addErrorMessage("Unable to Create Biller at the moment");

            }



        }catch (Exception e){

            LOGGER.error("unable to upload file");
            LOGGER.error(e.getMessage());
            addErrorMessage("Could not upload logo");
            return;
        }


    }

    public void getBillerList(){
        LOGGER.debug("about find all billers on the platform");
        filteredBillers = new ArrayList<>();
        billers = billerService.findAll();
    }

    public void onProvinceChange(){

        LOGGER.debug("selected state {} ", selectedAppStateProvinceId);
        appLgaList.clear();

        if(selectedAppStateProvinceId != null){

            Optional<AppStateProvince> foundAppStateProvince =
                    appStateProvinceService.findByID(selectedAppStateProvinceId);
            if(foundAppStateProvince.isPresent()){

                List<AppLga> foundLgas =
                        appLgaService.findAllByStateProvince(foundAppStateProvince.get());

                foundLgas.forEach(appLga -> {appLgaList.put(appLga.getName(), appLga.getId());});
            }
        }
    }

    public void onCountryChange(){


        LOGGER.debug("selected country is {} ", selectedCountryId);
        appStateProvinceList.clear();

        if(selectedCountryId != null){

            Optional<AppCountry> foundCountry =
                    appCountryService.findByID(selectedCountryId);

            if(foundCountry.isPresent()){

                List<AppStateProvince> foundStates =
                        appStateProvinceService.findAllByCountry(foundCountry.get());

                //prepare state
                foundStates.forEach(appStateProvince -> {appStateProvinceList.put(appStateProvince.getName(),
                        appStateProvince.getId());});

            }
            LOGGER.debug("no country selected");
        }
    }

    public void handleFileUpload(FileUploadEvent event) {
        FacesMessage message = new FacesMessage("Succesful", event.getFile().getFileName() + " is uploaded.");
        FacesContext.getCurrentInstance().addMessage(null, message);

        LOGGER.debug("finished uploading the file {} ", event.getFile().getFileName());

        uploadedFile = event.getFile();
    }


    /**
     * init the controller
     */

    @PreAuthorize("hasRole('" + AppConstant.RoleConstant.ROLE_CREATE_BILLER + "')")
    public void initCreateBillerForm(){

        LOGGER.debug("creating new biller object");

        billerToCreate = BillerConsumerUserAccountDto.builder().build();

        List<BillerType> billerTypes = billerTypeService.findAll();

        billerTypes.forEach(billerType -> billerTypeList.put(billerType.getName(), billerType.getId()));

        LOGGER.debug("init controller getting all stored banks in the system");
        List<Bank> foundBanks = bankService.findAll();

        LOGGER.debug("found a total of {} bank(s)", foundBanks.size());

         foundBanks.forEach(bank -> {
            bankList.put(bank.getName(), bank.getId());
        });

        LOGGER.debug("getting all stored settlement strategies in the system");
        List<SettlementStrategy> foundStrategyList = settlementStrategyService.findAll();

        foundStrategyList.forEach(settlementStrategy -> {

            settlementStrategyList.put(settlementStrategy.getName(),
                    settlementStrategy.getId());
        });

        LOGGER.debug("find all countries in the system");

        List<AppCountry> countries =
                appCountryService.findAll();

        countries.forEach(appCountry -> {
            appCountryList.put(appCountry.getName(), appCountry.getId());
        });


    }
}
