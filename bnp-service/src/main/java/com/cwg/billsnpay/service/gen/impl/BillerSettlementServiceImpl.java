package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.BillerSettlement;
import com.cwg.billsnpay.dto.domain.BillerSettlementDto;
import com.cwg.billsnpay.repository.BillerSettlementRepository;
import com.cwg.billsnpay.service.gen.BillerSettlementService;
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
public class BillerSettlementServiceImpl extends AbstractServiceImpl<BillerSettlement, String>
        implements BillerSettlementService{

    private static final Logger LOGGER = LoggerFactory.getLogger(BillerSettlementServiceImpl.class);

    @Inject
    private BillerSettlementRepository repository;

    public BillerSettlementServiceImpl() {
        super(BillerSettlement.class);
    }

    @Override
    public BillerSettlementRepository getRepository() {
        return repository;
    }

    public BillerSettlement findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public BillerSettlement getNewWithDefaults() {
        return new BillerSettlement();
    }

    @Override
    public BillerSettlementDto entity2DTO(BillerSettlement entity) {

        BillerSettlementDto dto
                = BillerSettlementDto
                .builder()
        
            .id(entity.getId())
                .description(entity.getDescription())
                .billerId(entity.getBiller().getId())
                .settlementAmount(entity.getSettlementAmount())
                .settlementDate(entity.getSettlementDate())
                .settlementModeId(entity.getSettlementMode().getId())
                .settlementReference(entity.getSettlementReference())
                .settlementStatusId(entity.getSettlementStatus().getId())
                .build();
        return dto;

    }

    @Override
    public Collection<BillerSettlementDto> entities2DTOs(Collection<BillerSettlement> entities) {
        Collection<BillerSettlementDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public BillerSettlement dto2Entity(BillerSettlementDto dto) {
        BillerSettlement one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<BillerSettlement> dtos2Entities(Collection<BillerSettlementDto> dtos) {
        Collection<BillerSettlement> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

