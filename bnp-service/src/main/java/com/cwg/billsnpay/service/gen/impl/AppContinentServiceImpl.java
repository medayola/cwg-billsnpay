package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.AppContinent;
import com.cwg.billsnpay.dto.domain.AppContinentDto;
import com.cwg.billsnpay.repository.AppContinentRepository;
import com.cwg.billsnpay.service.gen.AppContinentService;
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
public class AppContinentServiceImpl extends AbstractServiceImpl<AppContinent, String> implements AppContinentService{

    private static final Logger LOGGER = LoggerFactory.getLogger(AppContinentServiceImpl.class);

    @Inject
    private AppContinentRepository repository;

    public AppContinentServiceImpl() {
        super(AppContinent.class);
    }

    @Override
    public AppContinentRepository getRepository() {
        return repository;
    }

    public AppContinent findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public AppContinent getNewWithDefaults() {
        return new AppContinent();
    }

    @Override
    public AppContinentDto entity2DTO(AppContinent entity) {

        AppContinentDto dto
                = AppContinentDto
                .builder()
        
            .id(entity.getId())
                
            .name(entity.getName())
        
            .description(entity.getDescription())
                                                                    .build();
        return dto;

    }

    @Override
    public Collection<AppContinentDto> entities2DTOs(Collection<AppContinent> entities) {
        Collection<AppContinentDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public AppContinent dto2Entity(AppContinentDto dto) {
        AppContinent one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<AppContinent> dtos2Entities(Collection<AppContinentDto> dtos) {
        Collection<AppContinent> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

