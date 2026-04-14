package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.ServicePredefinedInput;
import com.cwg.billsnpay.dto.domain.ServicePredefinedInputDto;
import com.cwg.billsnpay.repository.ServicePredefinedInputRepository;
import com.cwg.billsnpay.service.gen.ServicePredefinedInputService;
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
public class ServicePredefinedInputServiceImpl extends AbstractServiceImpl<ServicePredefinedInput, String> implements ServicePredefinedInputService{

    private static final Logger LOGGER = LoggerFactory.getLogger(ServicePredefinedInputServiceImpl.class);

    @Inject
    private ServicePredefinedInputRepository repository;

    public ServicePredefinedInputServiceImpl() {
        super(ServicePredefinedInput.class);
    }

    @Override
    public ServicePredefinedInputRepository getRepository() {
        return repository;
    }

    public ServicePredefinedInput findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public ServicePredefinedInput getNewWithDefaults() {
        return new ServicePredefinedInput();
    }

    @Override
    public ServicePredefinedInputDto entity2DTO(ServicePredefinedInput entity) {

        ServicePredefinedInputDto dto
                = ServicePredefinedInputDto
                .builder()
        
            .id(entity.getId())
                
            .amount(entity.getAmount())
        
            .amountDescription(entity.getAmountDescription())
                .serviceId(entity.getService().getId())
                                                                    .build();
        return dto;

    }

    @Override
    public Collection<ServicePredefinedInputDto> entities2DTOs(Collection<ServicePredefinedInput> entities) {
        Collection<ServicePredefinedInputDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public ServicePredefinedInput dto2Entity(ServicePredefinedInputDto dto) {
        ServicePredefinedInput one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<ServicePredefinedInput> dtos2Entities(Collection<ServicePredefinedInputDto> dtos) {
        Collection<ServicePredefinedInput> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

