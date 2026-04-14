package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.BillerType;
import com.cwg.billsnpay.dto.domain.BillerTypeDto;
import com.cwg.billsnpay.repository.BillerTypeRepository;
import com.cwg.billsnpay.service.gen.BillerTypeService;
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
public class BillerTypeServiceImpl extends AbstractServiceImpl<BillerType, String> implements BillerTypeService{

    private static final Logger LOGGER = LoggerFactory.getLogger(BillerTypeServiceImpl.class);

    @Inject
    private BillerTypeRepository repository;

    public BillerTypeServiceImpl() {
        super(BillerType.class);
    }

    @Override
    public BillerTypeRepository getRepository() {
        return repository;
    }

    public BillerType findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public BillerType getNewWithDefaults() {
        return new BillerType();
    }

    @Override
    public BillerTypeDto entity2DTO(BillerType entity) {

        BillerTypeDto dto
                = BillerTypeDto
                .builder()
        
            .id(entity.getId())
                
            .name(entity.getName())
        
            .description(entity.getDescription())
                                                                    .build();
        return dto;

    }

    @Override
    public Collection<BillerTypeDto> entities2DTOs(Collection<BillerType> entities) {
        Collection<BillerTypeDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public BillerType dto2Entity(BillerTypeDto dto) {
        BillerType one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<BillerType> dtos2Entities(Collection<BillerTypeDto> dtos) {
        Collection<BillerType> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

