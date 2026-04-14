package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.AppGroupRole;
import com.cwg.billsnpay.dto.domain.AppGroupRoleDto;
import com.cwg.billsnpay.repository.AppGroupRoleRepository;
import com.cwg.billsnpay.service.gen.AppGroupRoleService;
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
public class AppGroupRoleServiceImpl extends AbstractServiceImpl<AppGroupRole, String> implements AppGroupRoleService{

    private static final Logger LOGGER = LoggerFactory.getLogger(AppGroupRoleServiceImpl.class);

    @Inject
    private AppGroupRoleRepository repository;

    public AppGroupRoleServiceImpl() {
        super(AppGroupRole.class);
    }

    @Override
    public AppGroupRoleRepository getRepository() {
        return repository;
    }

    public AppGroupRole findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public AppGroupRole getNewWithDefaults() {
        return new AppGroupRole();
    }

    @Override
    public AppGroupRoleDto entity2DTO(AppGroupRole entity) {

        AppGroupRoleDto dto
                = AppGroupRoleDto
                .builder()
        
            .id(entity.getId())
                            .appGroupId(entity.getAppGroup().getId())
                    .appRoleId(entity.getAppRole().getId())
                                                            .build();
        return dto;

    }

    @Override
    public Collection<AppGroupRoleDto> entities2DTOs(Collection<AppGroupRole> entities) {
        Collection<AppGroupRoleDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public AppGroupRole dto2Entity(AppGroupRoleDto dto) {
        AppGroupRole one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<AppGroupRole> dtos2Entities(Collection<AppGroupRoleDto> dtos) {
        Collection<AppGroupRole> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

