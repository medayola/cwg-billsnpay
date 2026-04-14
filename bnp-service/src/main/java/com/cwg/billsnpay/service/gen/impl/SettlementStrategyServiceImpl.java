package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.SettlementStrategy;
import com.cwg.billsnpay.dto.domain.SettlementStrategyDto;
import com.cwg.billsnpay.repository.SettlementStrategyRepository;
import com.cwg.billsnpay.service.gen.SettlementStrategyService;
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
public class SettlementStrategyServiceImpl extends AbstractServiceImpl<SettlementStrategy, String>
        implements SettlementStrategyService{

    private static final Logger LOGGER = LoggerFactory.getLogger(SettlementStrategyServiceImpl.class);

    @Inject
    private SettlementStrategyRepository repository;

    public SettlementStrategyServiceImpl() {
        super(SettlementStrategy.class);
    }

    @Override
    public SettlementStrategyRepository getRepository() {
        return repository;
    }

    public SettlementStrategy findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public SettlementStrategy getNewWithDefaults() {
        return new SettlementStrategy();
    }

    @Override
    public SettlementStrategyDto entity2DTO(SettlementStrategy entity) {

        SettlementStrategyDto dto
                = SettlementStrategyDto
                .builder()
        
            .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .build();
        return dto;

    }

    @Override
    public Collection<SettlementStrategyDto> entities2DTOs(Collection<SettlementStrategy> entities) {
        Collection<SettlementStrategyDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public SettlementStrategy dto2Entity(SettlementStrategyDto dto) {
        SettlementStrategy one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<SettlementStrategy> dtos2Entities(Collection<SettlementStrategyDto> dtos) {
        Collection<SettlementStrategy> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

