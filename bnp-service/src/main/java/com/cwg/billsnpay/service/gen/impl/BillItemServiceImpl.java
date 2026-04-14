package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.BillItem;
import com.cwg.billsnpay.dto.domain.BillItemDto;
import com.cwg.billsnpay.repository.BillItemRepository;
import com.cwg.billsnpay.service.gen.BillItemService;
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
public class BillItemServiceImpl extends AbstractServiceImpl<BillItem, String> implements BillItemService{

    private static final Logger LOGGER = LoggerFactory.getLogger(BillItemServiceImpl.class);

    @Inject
    private BillItemRepository repository;

    public BillItemServiceImpl() {
        super(BillItem.class);
    }

    @Override
    public BillItemRepository getRepository() {
        return repository;
    }

    public BillItem findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public BillItem getNewWithDefaults() {
        return new BillItem();
    }

    @Override
    public BillItemDto entity2DTO(BillItem entity) {

        BillItemDto dto
                = BillItemDto
                .builder()
        
            .id(entity.getId())
                            .billId(entity.getBill().getId())
        
            .name(entity.getName())
        
            .description(entity.getDescription())
        
            .amount(entity.getAmount())
        
            .uuid(entity.getUuid())
                                                                    .build();
        return dto;

    }

    @Override
    public Collection<BillItemDto> entities2DTOs(Collection<BillItem> entities) {
        Collection<BillItemDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public BillItem dto2Entity(BillItemDto dto) {
        BillItem one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<BillItem> dtos2Entities(Collection<BillItemDto> dtos) {
        Collection<BillItem> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

