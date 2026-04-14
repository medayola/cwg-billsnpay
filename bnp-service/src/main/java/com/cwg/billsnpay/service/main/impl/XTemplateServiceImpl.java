package com.cwg.billsnpay.service.main.impl;

import com.cwg.billsnpay.domain.AppFilePath;
import com.cwg.billsnpay.domain.Biller;
import com.cwg.billsnpay.domain.Template;
import com.cwg.billsnpay.domain.TemplateType;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.service.CreateTemplateDto;
import com.cwg.billsnpay.exception.ModelAlreadyExistException;
import com.cwg.billsnpay.exception.ModelNotFoundException;
import com.cwg.billsnpay.security.domain.XCurrentAppUserDto;
import com.cwg.billsnpay.service.gen.AppFilePathService;
import com.cwg.billsnpay.service.gen.BillerService;
import com.cwg.billsnpay.service.gen.TemplateService;
import com.cwg.billsnpay.service.gen.TemplateTypeService;
import com.cwg.billsnpay.service.main.XTemplateService;
import com.google.gson.Gson;
import freemarker.template.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.io.StringWriter;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 5/16/17 1:09 PM
 */
@Component
public class XTemplateServiceImpl implements XTemplateService {

    private static Logger LOGGER = LoggerFactory.getLogger(XTemplateServiceImpl.class);

    @Inject
    private TemplateService templateService;

    @Inject
    private BillerService billerService;

    @Inject
    private Configuration freemarkerConfiguration;

    @Inject
    private AppFilePathService appFilePathService;

    @Inject
    private TemplateTypeService templateTypeService;

    @Override
    public Optional<Template> getSystemTemplate(String templateTypeId) {

        LOGGER.debug("about to find system templates");
        List<Template> found  =
                templateService.getRepository().getDefaultByTemplateType(templateTypeId);


        if(found.size() > 0){

            return Optional.of(found.get(0));
        }

        return Optional.empty();
    }


    @Override
    public List<Template> getTemplatesByBiller(@NotNull String billerId) throws Exception {

        LOGGER.debug("about to get template by biller id {} ", billerId);

        Optional<Biller> foundBiller =  billerService.findByID(billerId);

        if(!foundBiller.isPresent())throw new ModelNotFoundException("invalid biller id " + billerId);

        LOGGER.debug("about to find all billers by template");

        return templateService.getRepository().findTemplateByBiller(foundBiller.get());

    }

    @Override
    public Optional<Template> createTemplate(Biller biller, CreateTemplateDto createTemplateDto,XCurrentAppUserDto xCurrentAppUserDto) {

        LOGGER.debug("about to create a new template");

       List<Template> existingTemplates =
               templateService.getRepository().findTemplateByBillerAndName(biller, createTemplateDto.getName());


        Optional<TemplateType> foundTemplateType =  templateTypeService.findByID(createTemplateDto.getTemplateTypeId());

        if(!foundTemplateType.isPresent()) throw new ModelNotFoundException("invalid template type");

        if(existingTemplates.size() > 0) throw new ModelAlreadyExistException(createTemplateDto.getName() + " already exists");

       LOGGER.debug("creating the template app file path");

      AppFilePath savedFilePath =  appFilePathService.saveNew(AppFilePath.builder()
               .fileName(createTemplateDto.getFileName())
               .fileType(createTemplateDto.getFileExtension())
               .status(AppConstant.NEW_ENTITY)
               .build(), xCurrentAppUserDto);



       Template createdTemplate = templateService.saveNew(Template.builder()
                       .appFilePath(savedFilePath)
                       .biller(biller)
                        .defaultFlag("N")
                        .name(createTemplateDto.getName())
                        .templateType(foundTemplateType.get())
                        .status(AppConstant.NEW_ENTITY)
                       .build(),
               xCurrentAppUserDto);


       LOGGER.debug("finished creating template {} ", createTemplateDto.getName());
        return Optional.of(createdTemplate);
    }

    @Override
    public Optional<String> process(Template template, Map<String, Object> map) {

        try{

            LOGGER.error(new Gson().toJson(map));

            LOGGER.debug("about to process the template {} ", template.getName());

            String templateFile = template.getAppFilePath().getFileName() +
                    "."+template.getAppFilePath().getFileType();

            freemarker.template.Template freemarkerTemplate = freemarkerConfiguration
                    .getTemplate(templateFile);

            StringWriter stringWriter = new StringWriter();
            freemarkerTemplate.process(map, stringWriter);

            return Optional.of(stringWriter.toString());

        }catch (Exception e){
            e.printStackTrace();
            LOGGER.error(e.getMessage());
        }

        return Optional.empty();
    }
}
