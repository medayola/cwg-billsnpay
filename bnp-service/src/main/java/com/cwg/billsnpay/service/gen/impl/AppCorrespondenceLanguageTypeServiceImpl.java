package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.AppCorrespondenceLanguageType;
import com.cwg.billsnpay.dto.domain.AppCorrespondenceLanguageTypeDto;
import com.cwg.billsnpay.repository.AppCorrespondenceLanguageTypeRepository;
import com.cwg.billsnpay.service.gen.AppCorrespondenceLanguageTypeService;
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
public class AppCorrespondenceLanguageTypeServiceImpl extends AbstractServiceImpl<AppCorrespondenceLanguageType, String> implements AppCorrespondenceLanguageTypeService{

    private static final Logger LOGGER = LoggerFactory.getLogger(AppCorrespondenceLanguageTypeServiceImpl.class);

    @Inject
    private AppCorrespondenceLanguageTypeRepository repository;

    public AppCorrespondenceLanguageTypeServiceImpl() {
        super(AppCorrespondenceLanguageType.class);
    }

    @Override
    public AppCorrespondenceLanguageTypeRepository getRepository() {
        return repository;
    }

    public AppCorrespondenceLanguageType findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public AppCorrespondenceLanguageType getNewWithDefaults() {
        return new AppCorrespondenceLanguageType();
    }

    @Override
    public AppCorrespondenceLanguageTypeDto entity2DTO(AppCorrespondenceLanguageType entity) {

        AppCorrespondenceLanguageTypeDto dto
                = AppCorrespondenceLanguageTypeDto
                .builder()
        
            .id(entity.getId())
                
            .name(entity.getName())
        
            .description(entity.getDescription())
                                                                            .build();
        return dto;

    }

    @Override
    public Collection<AppCorrespondenceLanguageTypeDto> entities2DTOs(Collection<AppCorrespondenceLanguageType> entities) {
        Collection<AppCorrespondenceLanguageTypeDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public AppCorrespondenceLanguageType dto2Entity(AppCorrespondenceLanguageTypeDto dto) {
        AppCorrespondenceLanguageType one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<AppCorrespondenceLanguageType> dtos2Entities(Collection<AppCorrespondenceLanguageTypeDto> dtos) {
        Collection<AppCorrespondenceLanguageType> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

