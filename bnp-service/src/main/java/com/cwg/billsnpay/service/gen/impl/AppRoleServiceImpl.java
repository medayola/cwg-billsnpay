package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.AppRole;
import com.cwg.billsnpay.dto.domain.AppRoleDto;
import com.cwg.billsnpay.repository.AppRoleRepository;
import com.cwg.billsnpay.service.gen.AppRoleService;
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
public class AppRoleServiceImpl extends AbstractServiceImpl<AppRole, String> implements AppRoleService{

    private static final Logger LOGGER = LoggerFactory.getLogger(AppRoleServiceImpl.class);

    @Inject
    private AppRoleRepository repository;

    public AppRoleServiceImpl() {
        super(AppRole.class);
    }

    @Override
    public AppRoleRepository getRepository() {
        return repository;
    }

    public AppRole findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public AppRole getNewWithDefaults() {
        return new AppRole();
    }

    @Override
    public AppRoleDto entity2DTO(AppRole entity) {

        AppRoleDto dto
                = AppRoleDto
                .builder()
        
            .id(entity.getId())
                
            .name(entity.getName())
        
            .description(entity.getDescription())
        
            .hidden(entity.isHidden())
                                                                    .build();
        return dto;

    }

    @Override
    public Collection<AppRoleDto> entities2DTOs(Collection<AppRole> entities) {
        Collection<AppRoleDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public AppRole dto2Entity(AppRoleDto dto) {
        AppRole one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<AppRole> dtos2Entities(Collection<AppRoleDto> dtos) {
        Collection<AppRole> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

