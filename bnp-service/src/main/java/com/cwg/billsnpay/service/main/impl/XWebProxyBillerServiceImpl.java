package com.cwg.billsnpay.service.main.impl;

import com.cwg.billsnpay.domain.WebProxyBiller;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.domain.xtras.ID;
import com.cwg.billsnpay.dto.domain.WebProxyBillerDto;
import com.cwg.billsnpay.security.domain.XCurrentAppUserDto;
import com.cwg.billsnpay.service.gen.WebProxyBillerService;
import com.cwg.billsnpay.service.main.XWebProxyBillerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.inject.Inject;
import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 4/25/17 1:39 PM
 */
@Service
@Transactional
public class XWebProxyBillerServiceImpl implements XWebProxyBillerService {

    private static Logger LOGGER = LoggerFactory
            .getLogger(XWebProxyBillerServiceImpl.class);

    @Inject
    private WebProxyBillerService webProxyBillerService;

    @Override
    public Optional<WebProxyBiller> createWebProxyBiller(WebProxyBillerDto webProxyBillerDto, XCurrentAppUserDto xCurrentAppUserDto) {

        LOGGER.debug("about to create the webproxybiller {} ", webProxyBillerDto);

        LOGGER.debug("check to find if the biller url already exists for the url {} ",
                webProxyBillerDto.getUrl());


        //prepare the url format
        if(webProxyBillerDto.getUrl().contains("http://")){
            webProxyBillerDto.setUrl(webProxyBillerDto.getUrl()
                    .replace("http://",
                            ""));
        }

        Optional<WebProxyBiller> found =
                webProxyBillerService.getRepository().findOneByUrl(webProxyBillerDto.getUrl());


        if(found.isPresent()){

            LOGGER.debug("url already exists returning the already existing webproxybiller");

            return found;
        }

        //save a new object
        LOGGER.debug("about saving new object");

        try{

            String generatedCode;

            while(true){

                generatedCode = ID.generateRandomCharacters(10);
                Optional<WebProxyBiller> existing =
                        webProxyBillerService.getRepository()
                                .findOneByCode(generatedCode);

                if(!existing.isPresent()){
                    break;
                }
            }

            WebProxyBiller saved = webProxyBillerService
                    .saveNew(WebProxyBiller
                                    .builder()
                                    .status(AppConstant.NEW_ENTITY)
                            .description(webProxyBillerDto.getDescription())
                            .url(webProxyBillerDto.getUrl())
                            .code(generatedCode)
                                    .build(),
                            xCurrentAppUserDto);

            LOGGER.debug("finished creating webProxyBiller");

            if(saved != null){

                return Optional.of(saved);
            }

        }catch (Exception e){
            LOGGER.error(e.getMessage());
        }

        return Optional.empty();
    }
}
