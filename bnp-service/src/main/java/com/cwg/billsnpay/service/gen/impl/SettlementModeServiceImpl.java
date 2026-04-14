package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.SettlementMode;
import com.cwg.billsnpay.dto.domain.SettlementModeDto;
import com.cwg.billsnpay.repository.SettlementModeRepository;
import com.cwg.billsnpay.service.gen.SettlementModeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.stream.Collectors;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: Jan 24, 2017 3:03:49 AM
 * -------------------------------------------------------------
 */
@Service
@Transactional
public class SettlementModeServiceImpl extends AbstractServiceImpl<SettlementMode, String>
        implements SettlementModeService{

    private static final Logger LOGGER = LoggerFactory.getLogger(SettlementModeServiceImpl.class);

    @Inject
    private SettlementModeRepository repository;

    public SettlementModeServiceImpl() {
        super(SettlementMode.class);
    }

    @Override
    public SettlementModeRepository getRepository() {
        return repository;
    }

    public SettlementMode findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public SettlementMode getNewWithDefaults() {
        return new SettlementMode();
    }

    @Override
    public SettlementModeDto entity2DTO(SettlementMode entity) {

        SettlementModeDto dto
                = SettlementModeDto
                .builder()
        
            .id(entity.getId())
                .name(entity.getName())
                .build();
        return dto;

    }

    @Override
    public Collection<SettlementModeDto> entities2DTOs(Collection<SettlementMode> entities) {
        Collection<SettlementModeDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public SettlementMode dto2Entity(SettlementModeDto dto) {
        SettlementMode one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<SettlementMode> dtos2Entities(Collection<SettlementModeDto> dtos) {
        Collection<SettlementMode> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

