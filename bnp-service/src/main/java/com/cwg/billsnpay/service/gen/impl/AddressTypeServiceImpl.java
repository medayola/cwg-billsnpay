package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.AddressType;
import com.cwg.billsnpay.dto.domain.AddressTypeDto;
import com.cwg.billsnpay.repository.AddressTypeRepository;
import com.cwg.billsnpay.service.gen.AddressTypeService;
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
public class AddressTypeServiceImpl extends AbstractServiceImpl<AddressType, String> implements AddressTypeService{

    private static final Logger LOGGER = LoggerFactory.getLogger(AddressTypeServiceImpl.class);

    @Inject
    private AddressTypeRepository repository;

    public AddressTypeServiceImpl() {
        super(AddressType.class);
    }

    @Override
    public AddressTypeRepository getRepository() {
        return repository;
    }

    public AddressType findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public AddressType getNewWithDefaults() {
        return new AddressType();
    }

    @Override
    public AddressTypeDto entity2DTO(AddressType entity) {

        AddressTypeDto dto
                = AddressTypeDto
                .builder()
        
            .id(entity.getId())
                
            .name(entity.getName())
        
            .description(entity.getDescription())
                                                                    .build();
        return dto;

    }

    @Override
    public Collection<AddressTypeDto> entities2DTOs(Collection<AddressType> entities) {
        Collection<AddressTypeDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public AddressType dto2Entity(AddressTypeDto dto) {
        AddressType one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<AddressType> dtos2Entities(Collection<AddressTypeDto> dtos) {
        Collection<AddressType> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

