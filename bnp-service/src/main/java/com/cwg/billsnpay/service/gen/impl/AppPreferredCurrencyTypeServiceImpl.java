package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.AppPreferredCurrencyType;
import com.cwg.billsnpay.dto.domain.AppPreferredCurrencyTypeDto;
import com.cwg.billsnpay.repository.AppPreferredCurrencyTypeRepository;
import com.cwg.billsnpay.service.gen.AppPreferredCurrencyTypeService;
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
public class AppPreferredCurrencyTypeServiceImpl extends AbstractServiceImpl<AppPreferredCurrencyType, String> implements AppPreferredCurrencyTypeService{

    private static final Logger LOGGER = LoggerFactory.getLogger(AppPreferredCurrencyTypeServiceImpl.class);

    @Inject
    private AppPreferredCurrencyTypeRepository repository;

    public AppPreferredCurrencyTypeServiceImpl() {
        super(AppPreferredCurrencyType.class);
    }

    @Override
    public AppPreferredCurrencyTypeRepository getRepository() {
        return repository;
    }

    public AppPreferredCurrencyType findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public AppPreferredCurrencyType getNewWithDefaults() {
        return new AppPreferredCurrencyType();
    }

    @Override
    public AppPreferredCurrencyTypeDto entity2DTO(AppPreferredCurrencyType entity) {

        AppPreferredCurrencyTypeDto dto
                = AppPreferredCurrencyTypeDto
                .builder()
        
            .id(entity.getId())
                
            .name(entity.getName())
        
            .description(entity.getDescription())
        
            .decimalEncoding(entity.getDecimalEncoding())
        
            .hexadecimalEncoding(entity.getHexadecimalEncoding())
                                                                    .build();
        return dto;

    }

    @Override
    public Collection<AppPreferredCurrencyTypeDto> entities2DTOs(Collection<AppPreferredCurrencyType> entities) {
        Collection<AppPreferredCurrencyTypeDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public AppPreferredCurrencyType dto2Entity(AppPreferredCurrencyTypeDto dto) {
        AppPreferredCurrencyType one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<AppPreferredCurrencyType> dtos2Entities(Collection<AppPreferredCurrencyTypeDto> dtos) {
        Collection<AppPreferredCurrencyType> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

