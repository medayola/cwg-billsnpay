package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.AppUserIdentification;
import com.cwg.billsnpay.dto.domain.AppUserIdentificationDto;
import com.cwg.billsnpay.repository.AppUserIdentificationRepository;
import com.cwg.billsnpay.service.gen.AppUserIdentificationService;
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
public class AppUserIdentificationServiceImpl extends AbstractServiceImpl<AppUserIdentification, String> implements AppUserIdentificationService{

    private static final Logger LOGGER = LoggerFactory.getLogger(AppUserIdentificationServiceImpl.class);

    @Inject
    private AppUserIdentificationRepository repository;

    public AppUserIdentificationServiceImpl() {
        super(AppUserIdentification.class);
    }

    @Override
    public AppUserIdentificationRepository getRepository() {
        return repository;
    }

    public AppUserIdentification findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public AppUserIdentification getNewWithDefaults() {
        return new AppUserIdentification();
    }

    @Override
    public AppUserIdentificationDto entity2DTO(AppUserIdentification entity) {

        AppUserIdentificationDto dto
                = AppUserIdentificationDto
                .builder()
        
            .id(entity.getId())
                            .appFilePathId(entity.getAppFilePath().getId())
                    .appIdentificationTypeId(entity.getAppIdentificationType().getId())
                    .appUserId(entity.getAppUser().getId())
        
            .description(entity.getDescription())
        
            .identificationNo(entity.getIdentificationNo())
                                                            .build();
        return dto;

    }

    @Override
    public Collection<AppUserIdentificationDto> entities2DTOs(Collection<AppUserIdentification> entities) {
        Collection<AppUserIdentificationDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public AppUserIdentification dto2Entity(AppUserIdentificationDto dto) {
        AppUserIdentification one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<AppUserIdentification> dtos2Entities(Collection<AppUserIdentificationDto> dtos) {
        Collection<AppUserIdentification> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

