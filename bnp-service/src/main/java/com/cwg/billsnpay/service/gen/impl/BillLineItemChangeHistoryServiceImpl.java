package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.BillLineItemChangeHistory;
import com.cwg.billsnpay.dto.domain.BillLineItemChangeHistoryDto;
import com.cwg.billsnpay.repository.BillLineItemChangeHistoryRepository;
import com.cwg.billsnpay.service.gen.BillLineItemChangeHistoryService;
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
public class BillLineItemChangeHistoryServiceImpl extends AbstractServiceImpl<BillLineItemChangeHistory, String> implements BillLineItemChangeHistoryService{

    private static final Logger LOGGER = LoggerFactory.getLogger(BillLineItemChangeHistoryServiceImpl.class);

    @Inject
    private BillLineItemChangeHistoryRepository repository;

    public BillLineItemChangeHistoryServiceImpl() {
        super(BillLineItemChangeHistory.class);
    }

    @Override
    public BillLineItemChangeHistoryRepository getRepository() {
        return repository;
    }

    public BillLineItemChangeHistory findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public BillLineItemChangeHistory getNewWithDefaults() {
        return new BillLineItemChangeHistory();
    }

    @Override
    public BillLineItemChangeHistoryDto entity2DTO(BillLineItemChangeHistory entity) {

        BillLineItemChangeHistoryDto dto
                = BillLineItemChangeHistoryDto
                .builder()
        
            .id(entity.getId())
                            .billId(entity.getBill().getId())
                    .billItemId(entity.getBillItem().getId())
        
            .amount(entity.getAmount())
        
            .oldBillItemUuid(entity.getOldBillItemUuid())
                                                            .build();
        return dto;

    }

    @Override
    public Collection<BillLineItemChangeHistoryDto> entities2DTOs(Collection<BillLineItemChangeHistory> entities) {
        Collection<BillLineItemChangeHistoryDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public BillLineItemChangeHistory dto2Entity(BillLineItemChangeHistoryDto dto) {
        BillLineItemChangeHistory one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<BillLineItemChangeHistory> dtos2Entities(Collection<BillLineItemChangeHistoryDto> dtos) {
        Collection<BillLineItemChangeHistory> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

