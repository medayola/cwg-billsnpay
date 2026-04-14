package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.AppUserTitle;
import com.cwg.billsnpay.dto.domain.AppUserTitleDto;
import com.cwg.billsnpay.repository.AppUserTitleRepository;
import com.cwg.billsnpay.service.gen.AppUserTitleService;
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
public class AppUserTitleServiceImpl extends AbstractServiceImpl<AppUserTitle, String> implements AppUserTitleService{

    private static final Logger LOGGER = LoggerFactory.getLogger(AppUserTitleServiceImpl.class);

    @Inject
    private AppUserTitleRepository repository;

    public AppUserTitleServiceImpl() {
        super(AppUserTitle.class);
    }

    @Override
    public AppUserTitleRepository getRepository() {
        return repository;
    }

    public AppUserTitle findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public AppUserTitle getNewWithDefaults() {
        return new AppUserTitle();
    }

    @Override
    public AppUserTitleDto entity2DTO(AppUserTitle entity) {

        AppUserTitleDto dto
                = AppUserTitleDto
                .builder()
        
            .id(entity.getId())
                
            .name(entity.getName())
                                                                    .build();
        return dto;

    }

    @Override
    public Collection<AppUserTitleDto> entities2DTOs(Collection<AppUserTitle> entities) {
        Collection<AppUserTitleDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public AppUserTitle dto2Entity(AppUserTitleDto dto) {
        AppUserTitle one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<AppUserTitle> dtos2Entities(Collection<AppUserTitleDto> dtos) {
        Collection<AppUserTitle> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

