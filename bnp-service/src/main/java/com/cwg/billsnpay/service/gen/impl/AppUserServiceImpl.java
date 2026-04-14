package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.AppUser;
import com.cwg.billsnpay.dto.domain.AppUserDto;
import com.cwg.billsnpay.repository.AppUserRepository;
import com.cwg.billsnpay.service.gen.AppUserService;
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
public class AppUserServiceImpl extends AbstractServiceImpl<AppUser, String> implements AppUserService{

    private static final Logger LOGGER = LoggerFactory.getLogger(AppUserServiceImpl.class);

    @Inject
    private AppUserRepository repository;

    public AppUserServiceImpl() {
        super(AppUser.class);
    }

    @Override
    public AppUserRepository getRepository() {
        return repository;
    }

    public AppUser findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public AppUser getNewWithDefaults() {
        return new AppUser();
    }

    @Override
    public AppUserDto entity2DTO(AppUser entity) {

        AppUserDto dto
                = AppUserDto
                .builder()
        
            .id(entity.getId())
                
            .uniqueUserCode(entity.getUniqueUserCode())
        
            .email(entity.getEmail())
        
            .password(entity.getPassword())
                                                                                                                    .appUserDetailId(entity.getAppUserDetail().getId())
                            .build();
        return dto;

    }

    @Override
    public Collection<AppUserDto> entities2DTOs(Collection<AppUser> entities) {
        Collection<AppUserDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public AppUser dto2Entity(AppUserDto dto) {
        AppUser one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<AppUser> dtos2Entities(Collection<AppUserDto> dtos) {
        Collection<AppUser> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

