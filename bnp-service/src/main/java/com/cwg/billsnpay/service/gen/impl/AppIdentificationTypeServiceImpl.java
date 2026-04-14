package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.AppIdentificationType;
import com.cwg.billsnpay.dto.domain.AppIdentificationTypeDto;
import com.cwg.billsnpay.repository.AppIdentificationTypeRepository;
import com.cwg.billsnpay.service.gen.AppIdentificationTypeService;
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
public class AppIdentificationTypeServiceImpl extends AbstractServiceImpl<AppIdentificationType, String> implements AppIdentificationTypeService{

    private static final Logger LOGGER = LoggerFactory.getLogger(AppIdentificationTypeServiceImpl.class);

    @Inject
    private AppIdentificationTypeRepository repository;

    public AppIdentificationTypeServiceImpl() {
        super(AppIdentificationType.class);
    }

    @Override
    public AppIdentificationTypeRepository getRepository() {
        return repository;
    }

    public AppIdentificationType findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public AppIdentificationType getNewWithDefaults() {
        return new AppIdentificationType();
    }

    @Override
    public AppIdentificationTypeDto entity2DTO(AppIdentificationType entity) {

        AppIdentificationTypeDto dto
                = AppIdentificationTypeDto
                .builder()
        
            .id(entity.getId())
                
            .name(entity.getName())
        
            .description(entity.getDescription())
                                                                    .build();
        return dto;

    }

    @Override
    public Collection<AppIdentificationTypeDto> entities2DTOs(Collection<AppIdentificationType> entities) {
        Collection<AppIdentificationTypeDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public AppIdentificationType dto2Entity(AppIdentificationTypeDto dto) {
        AppIdentificationType one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<AppIdentificationType> dtos2Entities(Collection<AppIdentificationTypeDto> dtos) {
        Collection<AppIdentificationType> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

