package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.ServiceTemp;
import com.cwg.billsnpay.dto.domain.ServiceTempDto;
import com.cwg.billsnpay.repository.ServiceTempRepository;
import com.cwg.billsnpay.service.gen.ServiceTempService;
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
public class ServiceTempServiceImpl extends AbstractServiceImpl<ServiceTemp, String> implements ServiceTempService{

    private static final Logger LOGGER = LoggerFactory.getLogger(ServiceTempServiceImpl.class);

    @Inject
    private ServiceTempRepository repository;

    public ServiceTempServiceImpl() {
        super(ServiceTemp.class);
    }

    @Override
    public ServiceTempRepository getRepository() {
        return repository;
    }

    public ServiceTemp findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public ServiceTemp getNewWithDefaults() {
        return new ServiceTemp();
    }

    @Override
    public ServiceTempDto entity2DTO(ServiceTemp entity) {

        ServiceTempDto dto
                = ServiceTempDto
                .builder()
        
            .id(entity.getId())
                .amount(entity.getAmount())
                .requestJson(entity.getRequestJson()).build();
        return dto;

    }

    @Override
    public Collection<ServiceTempDto> entities2DTOs(Collection<ServiceTemp> entities) {
        Collection<ServiceTempDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public ServiceTemp dto2Entity(ServiceTempDto dto) {
        ServiceTemp one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<ServiceTemp> dtos2Entities(Collection<ServiceTempDto> dtos) {
        Collection<ServiceTemp> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

