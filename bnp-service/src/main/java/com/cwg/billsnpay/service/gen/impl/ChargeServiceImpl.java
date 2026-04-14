package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.Charge;
import com.cwg.billsnpay.dto.domain.ChargeDto;
import com.cwg.billsnpay.repository.ChargeRepository;
import com.cwg.billsnpay.service.gen.ChargeService;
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
public class ChargeServiceImpl extends AbstractServiceImpl<Charge, String> implements ChargeService{

    private static final Logger LOGGER = LoggerFactory.getLogger(ChargeServiceImpl.class);

    @Inject
    private ChargeRepository repository;

    public ChargeServiceImpl() {
        super(Charge.class);
    }

    @Override
    public ChargeRepository getRepository() {
        return repository;
    }

    public Charge findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public Charge getNewWithDefaults() {
        return new Charge();
    }

    @Override
    public ChargeDto entity2DTO(Charge entity) {

        ChargeDto dto
                = ChargeDto
                .builder()
        
            .id(entity.getId())
                            .billerId(entity.getBiller().getId())
        
            .name(entity.getName())
        
            .hidden(entity.isHidden())
        
            .amount(entity.getAmount())
                                                                    .build();
        return dto;

    }

    @Override
    public Collection<ChargeDto> entities2DTOs(Collection<Charge> entities) {
        Collection<ChargeDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public Charge dto2Entity(ChargeDto dto) {
        Charge one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<Charge> dtos2Entities(Collection<ChargeDto> dtos) {
        Collection<Charge> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

