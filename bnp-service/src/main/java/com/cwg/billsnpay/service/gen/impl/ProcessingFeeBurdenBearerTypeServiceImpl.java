package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.ProcessingFeeBurdenBearerType;
import com.cwg.billsnpay.dto.domain.ProcessingFeeBurdenBearerTypeDto;
import com.cwg.billsnpay.repository.ProcessingFeeBurdenBearerTypeRepository;
import com.cwg.billsnpay.service.gen.ProcessingFeeBurdenBearerTypeService;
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
public class ProcessingFeeBurdenBearerTypeServiceImpl extends AbstractServiceImpl<ProcessingFeeBurdenBearerType, String> implements ProcessingFeeBurdenBearerTypeService{

    private static final Logger LOGGER = LoggerFactory.getLogger(ProcessingFeeBurdenBearerTypeServiceImpl.class);

    @Inject
    private ProcessingFeeBurdenBearerTypeRepository repository;

    public ProcessingFeeBurdenBearerTypeServiceImpl() {
        super(ProcessingFeeBurdenBearerType.class);
    }

    @Override
    public ProcessingFeeBurdenBearerTypeRepository getRepository() {
        return repository;
    }

    public ProcessingFeeBurdenBearerType findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public ProcessingFeeBurdenBearerType getNewWithDefaults() {
        return new ProcessingFeeBurdenBearerType();
    }

    @Override
    public ProcessingFeeBurdenBearerTypeDto entity2DTO(ProcessingFeeBurdenBearerType entity) {

        ProcessingFeeBurdenBearerTypeDto dto
                = ProcessingFeeBurdenBearerTypeDto
                .builder()
        
            .id(entity.getId())
                
            .name(entity.getName())
                                                                    .build();
        return dto;

    }

    @Override
    public Collection<ProcessingFeeBurdenBearerTypeDto> entities2DTOs(Collection<ProcessingFeeBurdenBearerType> entities) {
        Collection<ProcessingFeeBurdenBearerTypeDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public ProcessingFeeBurdenBearerType dto2Entity(ProcessingFeeBurdenBearerTypeDto dto) {
        ProcessingFeeBurdenBearerType one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<ProcessingFeeBurdenBearerType> dtos2Entities(Collection<ProcessingFeeBurdenBearerTypeDto> dtos) {
        Collection<ProcessingFeeBurdenBearerType> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

