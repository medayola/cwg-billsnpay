package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.AppProperty;
import com.cwg.billsnpay.dto.domain.AppPropertyDto;
import com.cwg.billsnpay.repository.AppPropertyRepository;
import com.cwg.billsnpay.service.gen.AppPropertyService;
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
public class AppPropertyServiceImpl extends AbstractServiceImpl<AppProperty, String> implements AppPropertyService{

    private static final Logger LOGGER = LoggerFactory.getLogger(AppPropertyServiceImpl.class);

    @Inject
    private AppPropertyRepository repository;

    public AppPropertyServiceImpl() {
        super(AppProperty.class);
    }

    @Override
    public AppPropertyRepository getRepository() {
        return repository;
    }

    public AppProperty findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public AppProperty getNewWithDefaults() {
        return new AppProperty();
    }

    @Override
    public AppPropertyDto entity2DTO(AppProperty entity) {

        AppPropertyDto dto
                = AppPropertyDto
                .builder()
        
            .id(entity.getId())
                
            .name(entity.getName())
        
            .value(entity.getValue())
        
            .defaultValue(entity.getDefaultValue())
                                                            .build();
        return dto;

    }

    @Override
    public Collection<AppPropertyDto> entities2DTOs(Collection<AppProperty> entities) {
        Collection<AppPropertyDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public AppProperty dto2Entity(AppPropertyDto dto) {
        AppProperty one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<AppProperty> dtos2Entities(Collection<AppPropertyDto> dtos) {
        Collection<AppProperty> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

