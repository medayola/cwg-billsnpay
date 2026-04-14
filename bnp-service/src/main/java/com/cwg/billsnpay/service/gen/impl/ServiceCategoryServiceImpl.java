package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.ServiceCategory;
import com.cwg.billsnpay.dto.domain.ServiceCategoryDto;
import com.cwg.billsnpay.repository.ServiceCategoryRepository;
import com.cwg.billsnpay.service.gen.ServiceCategoryService;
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
public class ServiceCategoryServiceImpl extends AbstractServiceImpl<ServiceCategory, String> implements ServiceCategoryService{

    private static final Logger LOGGER = LoggerFactory.getLogger(ServiceCategoryServiceImpl.class);

    @Inject
    private ServiceCategoryRepository repository;

    public ServiceCategoryServiceImpl() {
        super(ServiceCategory.class);
    }

    @Override
    public ServiceCategoryRepository getRepository() {
        return repository;
    }

    public ServiceCategory findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public ServiceCategory getNewWithDefaults() {
        return new ServiceCategory();
    }

    @Override
    public ServiceCategoryDto entity2DTO(ServiceCategory entity) {

        ServiceCategoryDto dto
                = ServiceCategoryDto
                .builder()
        
            .id(entity.getId())
                .name(entity.getName())
                .build();


        return dto;

    }

    @Override
    public Collection<ServiceCategoryDto> entities2DTOs(Collection<ServiceCategory> entities) {
        Collection<ServiceCategoryDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public ServiceCategory dto2Entity(ServiceCategoryDto dto) {
        ServiceCategory one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<ServiceCategory> dtos2Entities(Collection<ServiceCategoryDto> dtos) {
        Collection<ServiceCategory> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

