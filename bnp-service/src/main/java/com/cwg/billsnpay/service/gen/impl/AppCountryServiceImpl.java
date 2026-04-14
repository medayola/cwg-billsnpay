package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.AppCountry;
import com.cwg.billsnpay.dto.domain.AppCountryDto;
import com.cwg.billsnpay.repository.AppCountryRepository;
import com.cwg.billsnpay.service.gen.AppCountryService;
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
public class AppCountryServiceImpl extends AbstractServiceImpl<AppCountry, String> implements AppCountryService{

    private static final Logger LOGGER = LoggerFactory.getLogger(AppCountryServiceImpl.class);

    @Inject
    private AppCountryRepository repository;

    public AppCountryServiceImpl() {
        super(AppCountry.class);
    }

    @Override
    public AppCountryRepository getRepository() {
        return repository;
    }

    public AppCountry findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public AppCountry getNewWithDefaults() {
        return new AppCountry();
    }

    @Override
    public AppCountryDto entity2DTO(AppCountry entity) {

        AppCountryDto dto
                = AppCountryDto
                .builder()
        
            .id(entity.getId())
                            .appContinentId(entity.getAppContinent().getId())
                    .appCorrespondenceLanguageTypeId(entity.getAppCorrespondenceLanguageType().getId())
        
            .name(entity.getName())
                                                        
            .twoLetterCode(entity.getTwoLetterCode())
        
            .threeLetterCode(entity.getThreeLetterCode())
        
            .smsProvider(entity.getSmsProvider())
        
            .dialingCode(entity.getDialingCode())
                            .build();
        return dto;

    }

    @Override
    public Collection<AppCountryDto> entities2DTOs(Collection<AppCountry> entities) {
        Collection<AppCountryDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public AppCountry dto2Entity(AppCountryDto dto) {
        AppCountry one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<AppCountry> dtos2Entities(Collection<AppCountryDto> dtos) {
        Collection<AppCountry> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

