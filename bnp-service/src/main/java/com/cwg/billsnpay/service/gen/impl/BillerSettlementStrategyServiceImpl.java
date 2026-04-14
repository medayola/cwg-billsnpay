package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.BillerSettlementStrategy;
import com.cwg.billsnpay.dto.domain.BillerSettlementStrategyDto;
import com.cwg.billsnpay.repository.BillerSettlementStrategyRepository;
import com.cwg.billsnpay.service.gen.BillerSettlementStrategyService;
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
public class BillerSettlementStrategyServiceImpl extends AbstractServiceImpl<BillerSettlementStrategy, String>
        implements BillerSettlementStrategyService{

    private static final Logger LOGGER = LoggerFactory.getLogger(BillerSettlementStrategyServiceImpl.class);

    @Inject
    private BillerSettlementStrategyRepository repository;

    public BillerSettlementStrategyServiceImpl() {
        super(BillerSettlementStrategy.class);
    }

    @Override
    public BillerSettlementStrategyRepository getRepository() {
        return repository;
    }

    public BillerSettlementStrategy findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public BillerSettlementStrategy getNewWithDefaults() {
        return new BillerSettlementStrategy();
    }

    @Override
    public BillerSettlementStrategyDto entity2DTO(BillerSettlementStrategy entity) {

        BillerSettlementStrategyDto dto
                = BillerSettlementStrategyDto
                .builder()
        
            .id(entity.getId())
                .billerId(entity.getBiller().getId())
                .settlementStrategyId(entity.getSettlementStrategy().getId())
                .build();
        return dto;

    }

    @Override
    public Collection<BillerSettlementStrategyDto> entities2DTOs(Collection<BillerSettlementStrategy> entities) {
        Collection<BillerSettlementStrategyDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public BillerSettlementStrategy dto2Entity(BillerSettlementStrategyDto dto) {
        BillerSettlementStrategy one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<BillerSettlementStrategy> dtos2Entities(Collection<BillerSettlementStrategyDto> dtos) {
        Collection<BillerSettlementStrategy> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

