package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.AppDistrict;
import com.cwg.billsnpay.dto.domain.AppDistrictDto;
import com.cwg.billsnpay.repository.AppDistrictRepository;
import com.cwg.billsnpay.service.gen.AppDistrictService;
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
public class AppDistrictServiceImpl extends AbstractServiceImpl<AppDistrict, String> implements AppDistrictService{

    private static final Logger LOGGER = LoggerFactory.getLogger(AppDistrictServiceImpl.class);

    @Inject
    private AppDistrictRepository repository;

    public AppDistrictServiceImpl() {
        super(AppDistrict.class);
    }

    @Override
    public AppDistrictRepository getRepository() {
        return repository;
    }

    public AppDistrict findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public AppDistrict getNewWithDefaults() {
        return new AppDistrict();
    }

    @Override
    public AppDistrictDto entity2DTO(AppDistrict entity) {

        AppDistrictDto dto
                = AppDistrictDto
                .builder()
        
            .id(entity.getId())
                
            .name(entity.getName())
        
            .description(entity.getDescription())
                                                                    .build();
        return dto;

    }

    @Override
    public Collection<AppDistrictDto> entities2DTOs(Collection<AppDistrict> entities) {
        Collection<AppDistrictDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public AppDistrict dto2Entity(AppDistrictDto dto) {
        AppDistrict one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<AppDistrict> dtos2Entities(Collection<AppDistrictDto> dtos) {
        Collection<AppDistrict> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

