package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.AppUserType;
import com.cwg.billsnpay.dto.domain.AppUserTypeDto;
import com.cwg.billsnpay.repository.AppUserTypeRepository;
import com.cwg.billsnpay.service.gen.AppUserTypeService;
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
public class AppUserTypeServiceImpl extends AbstractServiceImpl<AppUserType, String> implements AppUserTypeService{

    private static final Logger LOGGER = LoggerFactory.getLogger(AppUserTypeServiceImpl.class);

    @Inject
    private AppUserTypeRepository repository;

    public AppUserTypeServiceImpl() {
        super(AppUserType.class);
    }

    @Override
    public AppUserTypeRepository getRepository() {
        return repository;
    }

    public AppUserType findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public AppUserType getNewWithDefaults() {
        return new AppUserType();
    }

    @Override
    public AppUserTypeDto entity2DTO(AppUserType entity) {

        AppUserTypeDto dto
                = AppUserTypeDto
                .builder()
        
            .id(entity.getId())
                
            .name(entity.getName())
        
            .description(entity.getDescription())
                                                                    .build();
        return dto;

    }

    @Override
    public Collection<AppUserTypeDto> entities2DTOs(Collection<AppUserType> entities) {
        Collection<AppUserTypeDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public AppUserType dto2Entity(AppUserTypeDto dto) {
        AppUserType one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<AppUserType> dtos2Entities(Collection<AppUserTypeDto> dtos) {
        Collection<AppUserType> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

