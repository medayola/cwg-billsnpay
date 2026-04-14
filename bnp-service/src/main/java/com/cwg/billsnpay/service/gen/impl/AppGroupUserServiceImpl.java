package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.AppGroupUser;
import com.cwg.billsnpay.dto.domain.AppGroupUserDto;
import com.cwg.billsnpay.repository.AppGroupUserRepository;
import com.cwg.billsnpay.service.gen.AppGroupUserService;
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
public class AppGroupUserServiceImpl extends AbstractServiceImpl<AppGroupUser, String> implements AppGroupUserService{

    private static final Logger LOGGER = LoggerFactory.getLogger(AppGroupUserServiceImpl.class);

    @Inject
    private AppGroupUserRepository repository;

    public AppGroupUserServiceImpl() {
        super(AppGroupUser.class);
    }

    @Override
    public AppGroupUserRepository getRepository() {
        return repository;
    }

    public AppGroupUser findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public AppGroupUser getNewWithDefaults() {
        return new AppGroupUser();
    }

    @Override
    public AppGroupUserDto entity2DTO(AppGroupUser entity) {

        AppGroupUserDto dto
                = AppGroupUserDto
                .builder()
        
            .id(entity.getId())
                            .appGroupId(entity.getAppGroup().getId())
                    .appUserId(entity.getAppUser().getId())
                                                            .build();
        return dto;

    }

    @Override
    public Collection<AppGroupUserDto> entities2DTOs(Collection<AppGroupUser> entities) {
        Collection<AppGroupUserDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public AppGroupUser dto2Entity(AppGroupUserDto dto) {
        AppGroupUser one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<AppGroupUser> dtos2Entities(Collection<AppGroupUserDto> dtos) {
        Collection<AppGroupUser> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

