package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.AppUserAddress;
import com.cwg.billsnpay.dto.domain.AppUserAddressDto;
import com.cwg.billsnpay.repository.AppUserAddressRepository;
import com.cwg.billsnpay.service.gen.AppUserAddressService;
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
public class AppUserAddressServiceImpl extends AbstractServiceImpl<AppUserAddress, String> implements AppUserAddressService{

    private static final Logger LOGGER = LoggerFactory.getLogger(AppUserAddressServiceImpl.class);

    @Inject
    private AppUserAddressRepository repository;

    public AppUserAddressServiceImpl() {
        super(AppUserAddress.class);
    }

    @Override
    public AppUserAddressRepository getRepository() {
        return repository;
    }

    public AppUserAddress findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public AppUserAddress getNewWithDefaults() {
        return new AppUserAddress();
    }

    @Override
    public AppUserAddressDto entity2DTO(AppUserAddress entity) {

        AppUserAddressDto dto
                = AppUserAddressDto
                .builder()
        
            .id(entity.getId())
                            .addressId(entity.getAddress().getId())
                    .appUserId(entity.getAppUser().getId())
        
            .currentAddress(entity.isCurrentAddress())
                                                            .build();
        return dto;

    }

    @Override
    public Collection<AppUserAddressDto> entities2DTOs(Collection<AppUserAddress> entities) {
        Collection<AppUserAddressDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public AppUserAddress dto2Entity(AppUserAddressDto dto) {
        AppUserAddress one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<AppUserAddress> dtos2Entities(Collection<AppUserAddressDto> dtos) {
        Collection<AppUserAddress> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

