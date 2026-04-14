package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.ServiceInputScheme;
import com.cwg.billsnpay.dto.domain.ServiceInputSchemeDto;
import com.cwg.billsnpay.repository.ServiceInputSchemeRepository;
import com.cwg.billsnpay.service.gen.ServiceInputSchemeService;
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
public class ServiceInputSchemeServiceImpl extends AbstractServiceImpl<ServiceInputScheme, String> implements ServiceInputSchemeService{

    private static final Logger LOGGER = LoggerFactory.getLogger(ServiceInputSchemeServiceImpl.class);

    @Inject
    private ServiceInputSchemeRepository repository;

    public ServiceInputSchemeServiceImpl() {
        super(ServiceInputScheme.class);
    }

    @Override
    public ServiceInputSchemeRepository getRepository() {
        return repository;
    }

    public ServiceInputScheme findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public ServiceInputScheme getNewWithDefaults() {
        return new ServiceInputScheme();
    }

    @Override
    public ServiceInputSchemeDto entity2DTO(ServiceInputScheme entity) {

        ServiceInputSchemeDto dto
                = ServiceInputSchemeDto
                .builder()
        
            .id(entity.getId())

                .description(entity.getDescription())
                .name(entity.getName())

                                                                    .build();
        return dto;

    }

    @Override
    public Collection<ServiceInputSchemeDto> entities2DTOs(Collection<ServiceInputScheme> entities) {
        Collection<ServiceInputSchemeDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public ServiceInputScheme dto2Entity(ServiceInputSchemeDto dto) {
        ServiceInputScheme one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<ServiceInputScheme> dtos2Entities(Collection<ServiceInputSchemeDto> dtos) {
        Collection<ServiceInputScheme> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

