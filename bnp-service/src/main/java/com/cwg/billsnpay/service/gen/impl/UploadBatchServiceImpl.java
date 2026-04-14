package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.UploadBatch;
import com.cwg.billsnpay.dto.domain.UploadBatchDto;
import com.cwg.billsnpay.repository.UploadBatchRepository;
import com.cwg.billsnpay.service.gen.UploadBatchService;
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
public class UploadBatchServiceImpl extends AbstractServiceImpl<UploadBatch, String>
        implements UploadBatchService{

    private static final Logger LOGGER = LoggerFactory.getLogger(UploadBatchServiceImpl.class);

    @Inject
    private UploadBatchRepository repository;

    public UploadBatchServiceImpl() {
        super(UploadBatch.class);
    }

    @Override
    public UploadBatchRepository getRepository() {
        return repository;
    }

    public UploadBatch findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public UploadBatch getNewWithDefaults() {
        return new UploadBatch();
    }

    @Override
    public UploadBatchDto entity2DTO(UploadBatch entity) {

        UploadBatchDto dto
                = UploadBatchDto
                .builder()
        
            .id(entity.getId())
                .batchStartDate(entity.getBatchStartDate())
                .billHeaderTemplate(entity.getBillHeaderTemplate())
                .recurrentFlag(entity.getRecurrentFlag())
                .recurrentFrequency(entity.getRecurrentFrequency())
                .batchEndDate(entity.getBatchEndDate())
                .customBillHeader(entity.getCustomBillHeader())
                .build();
        return dto;

    }

    @Override
    public Collection<UploadBatchDto> entities2DTOs(Collection<UploadBatch> entities) {
        Collection<UploadBatchDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public UploadBatch dto2Entity(UploadBatchDto dto) {
        UploadBatch one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<UploadBatch> dtos2Entities(Collection<UploadBatchDto> dtos) {
        Collection<UploadBatch> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

