package com.cwg.billsnpay.web.controller;

import com.cwg.billsnpay.domain.Biller;
import com.cwg.billsnpay.domain.Template;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.domain.xtras.ID;
import com.cwg.billsnpay.dto.service.CreateTemplateDto;
import com.cwg.billsnpay.service.gen.TemplateTypeService;
import com.cwg.billsnpay.service.main.XTemplateService;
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
import java.io.IOException;
import java.io.InputStream;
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
 * @created : 7/4/17 12:28 PM
 */

@PreAuthorize("hasRole('" + AppConstant.RoleConstant.ROLE_BILLER + "')")
@Component
@Scope("view")
public class TemplateController  extends AbstractBaseBackingBean{

    private final static Logger LOGGER = LoggerFactory.getLogger(TemplateController.class);

    @Inject
    private XUserService xUserService;

    private Biller biller;


    @Value("${freemarker.config.template.dir}")
    private String freemarkerTemplateDir;

    @Getter@Setter
    private List<Template> templates;

    private UploadedFile uploadedFile;

    @Getter@Setter
    private LinkedHashMap<String, String> templateTypeList = new LinkedHashMap<>();

    @Getter@Setter
    private CreateTemplateDto createTemplateDto;

    @Inject
    private TemplateTypeService templateTypeService;

    @Inject
    private XTemplateService xTemplateService;

    public void handleFileUpload(FileUploadEvent event) {
        FacesMessage message = new FacesMessage("Succesful", event.getFile().getFileName() + " is uploaded.");
        FacesContext.getCurrentInstance().addMessage(null, message);

        LOGGER.debug("finished uploading the file {} ", event.getFile().getFileName());
        uploadedFile = event.getFile();
    }


    public void initCreateNewTemplate(){

        LOGGER.debug("about to init create template ");
        Optional<Biller> foundBiller =  xUserService.isUserABiller(currentUser().getCurrentUserId());

        if(!foundBiller.isPresent()){
            LOGGER.error("invalid access user is not a biller");
            redirect("/");
        }

        biller = foundBiller.get();

        //init the create dto
        createTemplateDto = CreateTemplateDto.builder().build();


        List<String> ids = new ArrayList<>();
        ids.add(AppConstant.TEMPLATE_TYPE.PAYMENT_RECEIPT);
        ids.add(AppConstant.TEMPLATE_TYPE.INVOICE);

        templateTypeService.getRepository().findByIdIn(ids).forEach(templateType -> templateTypeList.put(templateType.getName(),
                templateType.getId()));


    }


    public void createNewTemplate(){

        LOGGER.debug("about to create a new template, will perform validation");

        if(uploadedFile == null){

            addErrorMessage("please upload a valid template file");
            return;
        }


        if(StringUtils.isEmpty(createTemplateDto.getTemplateTypeId())){

            addErrorMessage("please select a valid template type");
            return;
        }

        if(StringUtils.isEmpty(createTemplateDto.getName())){

            addErrorMessage("please enter the template name");
            return;
        }

        try {

            LOGGER.debug("about to upload the template file");

            InputStream input = uploadedFile.getInputstream();
            Path folder = Paths.get(freemarkerTemplateDir);

            String filename = "template_" + ID.generateRandomCharacters(8);
            String extension = FilenameUtils.getExtension(uploadedFile.getFileName());
            Path file = Files.createTempFile(folder, filename, "." + extension);

            Files.copy(input, file, StandardCopyOption.REPLACE_EXISTING);

            filename = FilenameUtils.getBaseName(file.getFileName().toString());

            LOGGER.debug("filename generated is {} ", filename);
            LOGGER.debug("extension generated is {} ", extension);
            createTemplateDto.setFileName(filename);
            createTemplateDto.setFileExtension(extension);

            LOGGER.debug("finished uploading template");

            //now create the template
            Optional<Template> createdTemplate =
                    xTemplateService.createTemplate(biller, createTemplateDto, currentUser());

            if(createdTemplate.isPresent()){
                LOGGER.debug("successfully created a new template");
                addSuccessMessage("successfully created new template " + createdTemplate.get().getName());
                createTemplateDto = CreateTemplateDto.builder().build();

            }else{

                addErrorMessage("can not create template at the moment");
            }

        }catch (IOException e){

            LOGGER.error(e.getMessage());
            LOGGER.error("unable to upload template at the moment");
            addErrorMessage("error uploading template file, please try again");


        }catch (Exception e){
            LOGGER.error("unable to create new template at the moment");
            LOGGER.error(e.getMessage());
            addErrorMessage(e.getMessage());
        }

    }


    public void initList(){

        try{
            LOGGER.debug("about to init the list of billers found");

            Optional<Biller> foundBiller =  xUserService.isUserABiller(currentUser().getCurrentUserId());

            if(!foundBiller.isPresent()){
                LOGGER.error("invalid access user is not a biller");
                redirect("/");
            }

            biller = foundBiller.get();

            templates = xTemplateService.getTemplatesByBiller(biller.getId());

            LOGGER.debug("finished initializing template page");

        }catch (Exception e){

            LOGGER.error(e.getMessage());
            redirect("/");
        }

    }
}
