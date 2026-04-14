package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.BillerConsumer;
import com.cwg.billsnpay.dto.domain.BillerConsumerDto;
import com.cwg.billsnpay.repository.BillerConsumerRepository;
import com.cwg.billsnpay.service.gen.BillerConsumerService;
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
public class BillerConsumerServiceImpl extends AbstractServiceImpl<BillerConsumer, String> implements BillerConsumerService{

    private static final Logger LOGGER = LoggerFactory.getLogger(BillerConsumerServiceImpl.class);

    @Inject
    private BillerConsumerRepository repository;

    public BillerConsumerServiceImpl() {
        super(BillerConsumer.class);
    }

    @Override
    public BillerConsumerRepository getRepository() {
        return repository;
    }

    public BillerConsumer findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public BillerConsumer getNewWithDefaults() {
        return new BillerConsumer();
    }

    @Override
    public BillerConsumerDto entity2DTO(BillerConsumer entity) {

        BillerConsumerDto dto
                = BillerConsumerDto
                .builder()
        
            .id(entity.getId())
                            .billerId(entity.getBiller().getId())
                    .appUserId(entity.getAppUser().getId())
        
            .billerUniqueIdForConsumer(entity.getBillerUniqueIdForConsumer())
                                                            .build();
        return dto;

    }

    @Override
    public Collection<BillerConsumerDto> entities2DTOs(Collection<BillerConsumer> entities) {
        Collection<BillerConsumerDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public BillerConsumer dto2Entity(BillerConsumerDto dto) {
        BillerConsumer one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<BillerConsumer> dtos2Entities(Collection<BillerConsumerDto> dtos) {
        Collection<BillerConsumer> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

