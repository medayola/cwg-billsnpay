package com.cwg.billsnpay.web.controller;

import com.cwg.billsnpay.domain.*;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.domain.ServicePredefinedInputDto;
import com.cwg.billsnpay.dto.service.AdhocServiceDto;
import com.cwg.billsnpay.exception.BillerServiceOfflineException;
import com.cwg.billsnpay.exception.ServiceRemoteOperationException;
import com.cwg.billsnpay.service.gen.AppFilePathService;
import com.cwg.billsnpay.service.gen.ServiceInputSchemeService;
import com.cwg.billsnpay.service.gen.ServicePredefinedInputService;
import com.cwg.billsnpay.service.gen.ServiceService;
import com.cwg.billsnpay.service.main.XBillerServiceService;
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
import org.springframework.util.StringUtils;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 6/5/17 1:55 PM
 */

@PreAuthorize("hasRole('" + AppConstant.RoleConstant.ROLE_BILLER + "')")
@Component
@Scope("view")
public class ServiceController extends AbstractBaseBackingBean {

    private static Logger LOGGER = LoggerFactory.getLogger(ServiceController.class);

    @Inject
    private XUserService xUserService;

    @Getter@Setter
    private boolean showAdvancedSettings;

    @Getter@Setter
    private String serviceId;

    @Getter
    @Setter
    private Biller biller;

    @Inject
    private XBillerServiceService xService;

    @Inject
    private AppFilePathService appFilePathService;

    @Inject
    private ServiceService serviceService;

    @Getter@Setter
    private AdhocServiceDto adhocServiceDto;

    @Getter
    @Setter
    private List<Service> services;

    @Getter@Setter
    private Service service;

    @Value("${biller.image.file.path}")
    private String billerImageUploadPath;

    @Inject
    private XBillerServiceService xBillerServiceService;

    @Getter@Setter
    private String serviceStatusMessage;

    @Getter@Setter
    private boolean serviceReady;

    @Getter@Setter
    private String definedAmountDescription;

    @Getter@Setter
    private BigDecimal definedAmount = new BigDecimal(0);


    @Getter@Setter
    private LinkedHashMap<String, String> foundServiceInputTypes = new LinkedHashMap<>();

    @Getter@Setter
    private boolean showPresetInput;

    @Getter@Setter
    private List<ServicePredefinedInputDto> predefinedInputDtos;

    @Getter@Setter
    private String selectedInputSchemeId;



    @Inject
    private ServiceInputSchemeService serviceInputSchemeService;

    public void toggleServiceStatus(){

        try{

            LOGGER.debug("about to toggle service status");
            xBillerServiceService.toogleService(service);

            LOGGER.debug("after toggle service called, will now get the current status");

            serviceStatusMessage = "";

            serviceReady = xBillerServiceService.getServiceStatus(service);

            if(serviceReady)serviceStatusMessage = "Service is Currently Available";

            LOGGER.debug("new service status");


        }catch (BillerServiceOfflineException e){

            LOGGER.error(e.getMessage());
            serviceStatusMessage = e.getMessage();
            serviceReady = false;

        } catch (ServiceRemoteOperationException e){

            LOGGER.error(e.getMessage());
            addErrorMessage(e.getMessage());

        }

        redirect("/app/service/services.srf");
    }

    public void initManage(){
        LOGGER.debug("about to init manage service");
        if(StringUtils.isEmpty(serviceId)){

            LOGGER.debug("empty service id");
            redirect("/");
            return;
        }


        Optional<Service> found =  serviceService.findByID(serviceId);

        if(!found.isPresent()){

            LOGGER.debug("could not find service {} ", serviceId);
            redirect("/");
            return;
        }

        service = found.get();

        serviceReady = false;


        try{
            LOGGER.debug("getting the service status from the url");
            serviceReady = xBillerServiceService.getServiceStatus(service);

        }catch (Exception e){

            LOGGER.error(e.getMessage());
            serviceStatusMessage = e.getMessage();
            serviceReady = false;
        }


        if(serviceReady){
            serviceStatusMessage = "Service is Currently Available !!!";
        }

        LOGGER.debug("service status is {} ", serviceStatusMessage);


    }

    public void initEdit(){

        showAdvancedSettings = false;
        LOGGER.debug("about to init edit");

        if(StringUtils.isEmpty(serviceId)){

            LOGGER.debug("empty service id");
            redirect("/");
            return;
        }

        Optional<Service> found =  serviceService.findByID(serviceId);

        if(!found.isPresent()){

            LOGGER.debug("could not find service {} ", serviceId);
            redirect("/");
            return;
        }



        service = found.get();
        LOGGER.debug("check if service has had keys generated ");

        //check if the service has keys generated, if keys dont exist generate
        if(service.getServiceClientID() == null || StringUtils.isEmpty(service.getServiceClientID())){
            LOGGER.debug("no key exists will begin generation");
            Optional<Service> updated = xService.generateServiceKey(service);

            updated.ifPresent(service -> this.service = service);
        }else{

            LOGGER.debug("keys have been previously generated");
        }

        initPresetAmount();
    }

    @Inject private ServicePredefinedInputService servicePredefinedInputService;


    private void initPresetAmount(){


        if(service.getServiceInputScheme() != null){

            selectedInputSchemeId = service.getServiceInputScheme().getId();
            prepareServiceInputSchemeDropDown();
            if(AppConstant.SERVICE_INPUT_SCHEME.FIXED.equalsIgnoreCase(service.getServiceInputScheme().getId())){

                showPresetInput = true;
                predefinedInputDtos = (List<ServicePredefinedInputDto>) servicePredefinedInputService.entities2DTOs(servicePredefinedInputService.getRepository().findByService(service));

            }
        }


    }

    public void updateShowAdvancedSettings(){


        showAdvancedSettings = !showAdvancedSettings;
        LOGGER.debug("updated advancedSettings to {} ", showAdvancedSettings);

    }

    public void updateService(){
        LOGGER.debug("about to update service");

        Optional<Service> serviceToBeUpdated =
                serviceService.findByID(serviceId);




        if(serviceToBeUpdated.isPresent()){

            LOGGER.debug("service found will begin gathering data");

            if(!StringUtils.isEmpty(service.getDescription())){
                serviceToBeUpdated.get().setDescription(service.getDescription());
            }

            if(!StringUtils.isEmpty(service.getName())){
                serviceToBeUpdated.get().setName(service.getName());
            }

            if(!StringUtils.isEmpty(service.getCheckStatusUrl())){
                serviceToBeUpdated.get().setCheckStatusUrl(service.getCheckStatusUrl());
            }

            if(!StringUtils.isEmpty(service.getRemoteControlUrl())){
                serviceToBeUpdated.get().setRemoteControlUrl(service.getRemoteControlUrl());
            }

            if(!StringUtils.isEmpty(service.getCallBackUrl())){
                serviceToBeUpdated.get().setCallBackUrl(service.getCallBackUrl());
            }

            if(!StringUtils.isEmpty(service.getValidationUrl())){
                serviceToBeUpdated.get().setValidationUrl(service.getValidationUrl());
            }

            if(!StringUtils.isEmpty(service.getServiceIdentifierName())){
                serviceToBeUpdated.get().setServiceIdentifierName(service.getServiceIdentifierName());
            }

            if(service.getMaximumAmount().compareTo(new BigDecimal(0)) > 0){
                serviceToBeUpdated.get().setMaximumAmount(service.getMaximumAmount());
            }

            if(service.getMinimumAmount().compareTo(new BigDecimal(0)) > 0){
                serviceToBeUpdated.get().setMinimumAmount(service.getMinimumAmount());
            }


            if(AppConstant.SERVICE_INPUT_SCHEME.FIXED.equalsIgnoreCase(selectedInputSchemeId)){

                if(predefinedInputDtos == null || predefinedInputDtos.size() < 1){
                    LOGGER.error("user must define at least one preset");
                    addErrorMessage("Please define at least one preset for fixed scheme");
                    return;
                }
            }


            LOGGER.debug("about checking if a file was uploaded");
            AppFilePath appFilePath = null;
            if(uploadedFile != null){

                LOGGER.debug("file was uploaded, will begin creating new file path");
                try{
                    InputStream input = uploadedFile.getInputstream();
                    Path folder = Paths.get(billerImageUploadPath);

                    String filename, extension;
                    filename = "logo";
                    extension = FilenameUtils.getExtension(uploadedFile.getFileName());
                    Path file = Files.createTempFile(folder, filename, "." + extension);

                    Files.copy(input, file, StandardCopyOption.REPLACE_EXISTING);

                    filename = FilenameUtils.getBaseName(file.getFileName().toString());

                    appFilePath = appFilePathService.saveNew(AppFilePath.builder()
                                    .fileName(filename)
                                    .fileType(extension)
                                    .status(AppConstant.NEW_ENTITY)
                                    .build(),
                            currentUser());


                }catch (Exception e){
                    LOGGER.error(e.getMessage());
                }

                if(appFilePath != null){

                    serviceToBeUpdated.get().setAppFilePath(appFilePath);
                }


            }

            try{

                LOGGER.debug("about to update service proper");

                Optional<ServiceInputScheme> foundServiceInputScheme =
                        serviceInputSchemeService.findByID(selectedInputSchemeId);

                service.setServiceInputScheme(foundServiceInputScheme.get());
                service =
                        serviceService.saveUpdate(serviceToBeUpdated.get(), currentUser());

                List<ServicePredefinedInput> servicePredefinedInputs =
                        servicePredefinedInputService.getRepository().findByService(service);

                LOGGER.debug("about deleting all the current service inputs");
                servicePredefinedInputService.delete(servicePredefinedInputs);

                servicePredefinedInputs = new ArrayList<>();
                for(ServicePredefinedInputDto dto: predefinedInputDtos){

                    servicePredefinedInputs.add(ServicePredefinedInput.builder()
                            .service(service)
                            .status(AppConstant.NEW_ENTITY)
                            .amountDescription(dto.getAmountDescription())
                            .amount(dto.getAmount())
                            .build());
                }

                servicePredefinedInputService.saveNew(servicePredefinedInputs, currentUser());


                addInfoMessage("service updated successfully");
            }catch (Exception e){

                LOGGER.error(e.getMessage());
                addErrorMessage("Unable to update service");
            }

        }
    }

    public void removePresetAmount(ServicePredefinedInputDto servicePredefinedInputDto){
        LOGGER.debug("about to remove a preset definition");
        predefinedInputDtos.remove(servicePredefinedInputDto);
    }


    public void addPresetAmount(){

        LOGGER.debug("add preset amount was clicked");
        boolean invalidInput = false;
        String errrorMsg = "";

        if(new BigDecimal(1).compareTo(definedAmount) < 0){


            LOGGER.debug("about to add preset amount {} {}", definedAmount, definedAmountDescription);
            if(predefinedInputDtos == null){
                predefinedInputDtos = new ArrayList<>();
            }

            for(ServicePredefinedInputDto dto: predefinedInputDtos){

                if(dto.getAmount().compareTo(definedAmount) == 0){
                    invalidInput = true;
                    errrorMsg = "Amount already defined before";
                    break;
                }
            }
            if(!invalidInput){

                predefinedInputDtos.add(ServicePredefinedInputDto.builder()
                        .amount(definedAmount)
                        .amountDescription(definedAmountDescription)
                        .build());

                definedAmount = new BigDecimal(0);
                definedAmountDescription = "";
            }


        }else {
            invalidInput = true;
            LOGGER.error("invalid amount");
            errrorMsg = "Amount must be greater than 0";
        }

        if(invalidInput){
            LOGGER.error("sending error msg {} to the front ", errrorMsg);
            addErrorMessage(errrorMsg);
        }

    }

    public void createService(){

        LOGGER.debug("about to create service");
        try{

            LOGGER.debug("check if user uploaded a file");
            String filename = null, extension = null;
            if(uploadedFile != null){

                InputStream input = uploadedFile.getInputstream();
                Path folder = Paths.get(billerImageUploadPath);

                filename = "logo";
                extension = FilenameUtils.getExtension(uploadedFile.getFileName());
                Path file = Files.createTempFile(folder, filename, "." + extension);

                Files.copy(input, file, StandardCopyOption.REPLACE_EXISTING);

                filename = FilenameUtils.getBaseName(file.getFileName().toString());

                LOGGER.debug("filename generated is {} ", filename);
                LOGGER.debug("extension generated is {} ", extension);

            }

            boolean isCallBackRequired = true;
            if(StringUtils.isEmpty(adhocServiceDto.getCallbackUrl())){
                isCallBackRequired = false;
            }

            if(AppConstant.SERVICE_INPUT_SCHEME.FIXED.equalsIgnoreCase(adhocServiceDto.getServiceInputSchemeId())){

                LOGGER.debug("fixed was selected validating the presets");

                if(predefinedInputDtos.size() < 1){

                    LOGGER.error("user must define at least one preset");
                    addErrorMessage("Please define at least one preset for fixed scheme");
                    return;
                }
            }


            adhocServiceDto.setServicePredefinedInputDtoList(predefinedInputDtos);

            Optional<Service> created =
                    xService.createAdhocService(biller,
                            adhocServiceDto.getServiceName(),
                            adhocServiceDto.getServiceDescription(),
                            filename, extension,
                    adhocServiceDto.getMaximumAmount(), adhocServiceDto.getMinimumAmount(),
                    adhocServiceDto.getServiceIdentifierName(),
                    adhocServiceDto.getCallbackUrl(),
                    adhocServiceDto.getValidationUrl(),
                          adhocServiceDto.getServiceInputSchemeId(),
                    adhocServiceDto.getServicePredefinedInputDtoList(),
                    isCallBackRequired, currentUser());

            if(created.isPresent()){

                FacesMessage message = new FacesMessage("Successful created service");
                FacesContext.getCurrentInstance().addMessage(null, message);


                resetCreateForm();


            }else{

                FacesMessage message = new FacesMessage("Could not create service at the moment");
                FacesContext.getCurrentInstance().addMessage(null, message);

            }

        }catch (Exception e){

            LOGGER.error(e.getMessage());
            FacesMessage message = new FacesMessage(e.getMessage());
            FacesContext.getCurrentInstance().addMessage(null, message);
        }
    }

    public boolean validateBillerInfo(){

        Optional<Biller> currentBiller =
                xUserService.getBillerAdminAssignedBiller(currentUser().getCurrentUserId());

        if(!currentBiller.isPresent()){
            redirect("/");
            return false;
        }

        biller = currentBiller.get();


        return  true;
    }

    public void validateInputType(){
        if(adhocServiceDto == null){
            showPresetInput = (AppConstant.SERVICE_INPUT_SCHEME.FIXED.equals(selectedInputSchemeId));
        }else
        showPresetInput = (AppConstant.SERVICE_INPUT_SCHEME.FIXED.equals(adhocServiceDto.getServiceInputSchemeId()));
    }

    private void resetCreateForm(){

        adhocServiceDto = AdhocServiceDto.builder()
                .maximumAmount(new BigDecimal(0))
                .minimumAmount(new BigDecimal(0))
                .validationUrl(AppConstant.BILLS_N_PAY_DEFAULT_SERVICE_URL)
                .callbackUrl(AppConstant.BILLS_N_PAY_DEFAULT_SERVICE_URL)

                //default the scheme to variable
                .serviceInputSchemeId(AppConstant.SERVICE_INPUT_SCHEME.VARIABLE)
                .servicePredefinedInputDtoList(new ArrayList<>())
                .build();

        showPresetInput = false;

    }
    public void initCreateAdhocService(){

        LOGGER.debug("about to init the create adhoc service form");

        if(!validateBillerInfo()){
            return;
        }

        resetCreateForm();


        prepareServiceInputSchemeDropDown();
    }

    /**
     * prepare the service input scheme drop down for deployment
     */
    public void prepareServiceInputSchemeDropDown(){
        List<ServiceInputScheme> foundSchemes = serviceInputSchemeService.findAll();

        for(ServiceInputScheme serviceInputScheme : foundSchemes){

            foundServiceInputTypes.put(serviceInputScheme.getName(), serviceInputScheme.getId());
        }

    }

    @Getter@Setter
    private UploadedFile uploadedFile;

    public void handleFileUpload(FileUploadEvent event) {
        FacesMessage message = new FacesMessage("Successful", event.getFile().getFileName() + " is uploaded.");
        FacesContext.getCurrentInstance().addMessage(null, message);

        LOGGER.debug("finished uploading the file {} ", event.getFile().getFileName());

        uploadedFile = event.getFile();
    }


    public void initList(){

        if(!validateBillerInfo()){
            return;
        }

        LOGGER.debug("about to init the list of all created services");


        LOGGER.debug("finding all created services of biller");
        services =  xService.findServiceByBiller(biller);

    }
}
