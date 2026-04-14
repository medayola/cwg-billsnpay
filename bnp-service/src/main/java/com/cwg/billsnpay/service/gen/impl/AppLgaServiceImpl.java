package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.AppLga;
import com.cwg.billsnpay.domain.AppStateProvince;
import com.cwg.billsnpay.dto.domain.AppLgaDto;
import com.cwg.billsnpay.repository.AppLgaRepository;
import com.cwg.billsnpay.service.gen.AppLgaService;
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
public class AppLgaServiceImpl extends AbstractServiceImpl<AppLga, String> implements AppLgaService{

    private static final Logger LOGGER = LoggerFactory.getLogger(AppLgaServiceImpl.class);

    @Inject
    private AppLgaRepository repository;

    public AppLgaServiceImpl() {
        super(AppLga.class);
    }

    @Override
    public List<AppLga> findAllByStateProvince(AppStateProvince appStateProvince) {
        return repository.findAllAppLgaByStateProvince(appStateProvince);
    }

    @Override
    public AppLgaRepository getRepository() {
        return repository;
    }

    public AppLga findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public AppLga getNewWithDefaults() {
        return new AppLga();
    }

    @Override
    public AppLgaDto entity2DTO(AppLga entity) {

        AppLgaDto dto
                = AppLgaDto
                .builder()
        
            .id(entity.getId())
                            .appStateProvinceId(entity.getAppStateProvince().getId())
        
            .name(entity.getName())
        
            .lgaCode(entity.getLgaCode())
                                                                    .build();
        return dto;

    }

    @Override
    public Collection<AppLgaDto> entities2DTOs(Collection<AppLga> entities) {
        Collection<AppLgaDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public AppLga dto2Entity(AppLgaDto dto) {
        AppLga one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<AppLga> dtos2Entities(Collection<AppLgaDto> dtos) {
        Collection<AppLga> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

