package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.SettlementStatus;
import com.cwg.billsnpay.dto.domain.SettlementStatusDto;
import com.cwg.billsnpay.repository.SettlementStatusRepository;
import com.cwg.billsnpay.service.gen.SettlementStatusService;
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
public class SettlementStatusServiceImpl extends AbstractServiceImpl<SettlementStatus, String>
        implements SettlementStatusService{

    private static final Logger LOGGER = LoggerFactory.getLogger(SettlementStatusServiceImpl.class);

    @Inject
    private SettlementStatusRepository repository;

    public SettlementStatusServiceImpl() {
        super(SettlementStatus.class);
    }

    @Override
    public SettlementStatusRepository getRepository() {
        return repository;
    }

    public SettlementStatus findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public SettlementStatus getNewWithDefaults() {
        return new SettlementStatus();
    }

    @Override
    public SettlementStatusDto entity2DTO(SettlementStatus entity) {

        SettlementStatusDto dto
                = SettlementStatusDto
                .builder()
        
            .id(entity.getId())
                .name(entity.getName())
                .build();
        return dto;

    }

    @Override
    public Collection<SettlementStatusDto> entities2DTOs(Collection<SettlementStatus> entities) {
        Collection<SettlementStatusDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public SettlementStatus dto2Entity(SettlementStatusDto dto) {
        SettlementStatus one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<SettlementStatus> dtos2Entities(Collection<SettlementStatusDto> dtos) {
        Collection<SettlementStatus> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

