package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.Address;
import com.cwg.billsnpay.dto.domain.AddressDto;
import com.cwg.billsnpay.repository.AddressRepository;
import com.cwg.billsnpay.service.gen.AddressService;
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
public class AddressServiceImpl extends AbstractServiceImpl<Address, String> implements AddressService{

    private static final Logger LOGGER = LoggerFactory.getLogger(AddressServiceImpl.class);

    @Inject
    private AddressRepository repository;

    public AddressServiceImpl() {
        super(Address.class);
    }

    @Override
    public AddressRepository getRepository() {
        return repository;
    }

    public Address findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public Address getNewWithDefaults() {
        return new Address();
    }

    @Override
    public AddressDto entity2DTO(Address entity) {

        AddressDto dto
                = AddressDto
                .builder()
        
            .id(entity.getId())
                            .addressTypeId(entity.getAddressType().getId())
                    .appLgaId(entity.getAppLga().getId())
        
            .address1(entity.getAddress1())
        
            .address2(entity.getAddress2())
        
            .city(entity.getCity())
        
            .street(entity.getStreet())
                                                                    .build();
        return dto;

    }

    @Override
    public Collection<AddressDto> entities2DTOs(Collection<Address> entities) {
        Collection<AddressDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public Address dto2Entity(AddressDto dto) {
        Address one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<Address> dtos2Entities(Collection<AddressDto> dtos) {
        Collection<Address> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

