package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.AppCountry;
import com.cwg.billsnpay.domain.AppStateProvince;
import com.cwg.billsnpay.dto.domain.AppStateProvinceDto;
import com.cwg.billsnpay.repository.AppStateProvinceRepository;
import com.cwg.billsnpay.service.gen.AppStateProvinceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: Nov 26, 2016 9:54:25 AM
 * -------------------------------------------------------------
 */
@Service
@Transactional
public class AppStateProvinceServiceImpl extends AbstractServiceImpl<AppStateProvince, String> implements AppStateProvinceService{

    private static final Logger LOGGER = LoggerFactory.getLogger(AppStateProvinceServiceImpl.class);

    @Inject
    private AppStateProvinceRepository repository;

    public AppStateProvinceServiceImpl() {
        super(AppStateProvince.class);
    }

    @Override
    public AppStateProvinceRepository getRepository() {
        return repository;
    }

    public AppStateProvince findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public AppStateProvince getNewWithDefaults() {
        return new AppStateProvince();
    }

    @Override
    public List<AppStateProvince> findAllByCountry(AppCountry appCountry) {
        return repository.findAllByAppCountry(appCountry);
    }

    @Override
    public AppStateProvinceDto entity2DTO(AppStateProvince entity) {

        AppStateProvinceDto dto
                = AppStateProvinceDto
                .builder()
        
            .id(entity.getId())
                            .appCountryId(entity.getAppCountry().getId())
        
            .name(entity.getName())
        
            .stateCode(entity.getStateCode())
        
            .capital(entity.getCapital())
                                                                    .build();
        return dto;

    }

    @Override
    public Collection<AppStateProvinceDto> entities2DTOs(Collection<AppStateProvince> entities) {
        Collection<AppStateProvinceDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public AppStateProvince dto2Entity(AppStateProvinceDto dto) {
        AppStateProvince one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<AppStateProvince> dtos2Entities(Collection<AppStateProvinceDto> dtos) {
        Collection<AppStateProvince> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

