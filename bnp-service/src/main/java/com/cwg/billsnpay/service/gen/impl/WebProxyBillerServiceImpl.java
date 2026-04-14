package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.WebProxyBiller;
import com.cwg.billsnpay.dto.domain.WebProxyBillerDto;
import com.cwg.billsnpay.repository.WebProxyBillerRepository;
import com.cwg.billsnpay.service.gen.WebProxyBillerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.stream.Collectors;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: Nov 26, 2016 9:54:25 AM
 * -------------------------------------------------------------
 */

@Service
@Transactional
public class WebProxyBillerServiceImpl extends AbstractServiceImpl<WebProxyBiller, String> implements WebProxyBillerService{

    private static final Logger LOGGER = LoggerFactory.getLogger(WebProxyBillerServiceImpl.class);

    @Inject
    private WebProxyBillerRepository repository;

    public WebProxyBillerServiceImpl() {
        super(WebProxyBiller.class);
    }

    @Override
    public WebProxyBillerRepository getRepository() {
        return repository;
    }

    public WebProxyBiller findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public WebProxyBiller getNewWithDefaults() {
        return new WebProxyBiller();
    }

    @Override
    public WebProxyBillerDto entity2DTO(WebProxyBiller entity) {

        WebProxyBillerDto dto
                = WebProxyBillerDto
                .builder()
            .id(entity.getId())
                .code(entity.getCode())
                .description(entity.getCode())
                .url(entity.getUrl())
                .status(entity.getStatus())
                .build();
        return dto;

    }

    @Override
    public Collection<WebProxyBillerDto> entities2DTOs(Collection<WebProxyBiller> entities) {
        Collection<WebProxyBillerDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public WebProxyBiller dto2Entity(WebProxyBillerDto dto) {
        WebProxyBiller one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<WebProxyBiller> dtos2Entities(Collection<WebProxyBillerDto> dtos) {
        Collection<WebProxyBiller> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

