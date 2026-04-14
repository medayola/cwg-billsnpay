package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.UploadBatchConsumer;
import com.cwg.billsnpay.dto.domain.UploadBatchConsumerDto;
import com.cwg.billsnpay.repository.UploadBatchConsumerRepository;
import com.cwg.billsnpay.service.gen.UploadBatchConsumerService;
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
public class UploadBatchConsumerServiceImpl extends AbstractServiceImpl<UploadBatchConsumer, String>
        implements UploadBatchConsumerService{

    private static final Logger LOGGER = LoggerFactory.getLogger(UploadBatchConsumerServiceImpl.class);

    @Inject
    private UploadBatchConsumerRepository repository;

    public UploadBatchConsumerServiceImpl() {
        super(UploadBatchConsumer.class);
    }

    @Override
    public UploadBatchConsumerRepository getRepository() {
        return repository;
    }

    public UploadBatchConsumer findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public UploadBatchConsumer getNewWithDefaults() {
        return new UploadBatchConsumer();
    }

    @Override
    public UploadBatchConsumerDto entity2DTO(UploadBatchConsumer entity) {

        UploadBatchConsumerDto dto
                = UploadBatchConsumerDto
                .builder()
        
            .id(entity.getId())
                .uploadBatchId(entity.getUploadBatch().getId())
                .appUserId(entity.getAppUser().getId())
                .build();
        return dto;

    }

    @Override
    public Collection<UploadBatchConsumerDto> entities2DTOs(Collection<UploadBatchConsumer> entities) {
        Collection<UploadBatchConsumerDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public UploadBatchConsumer dto2Entity(UploadBatchConsumerDto dto) {
        UploadBatchConsumer one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<UploadBatchConsumer> dtos2Entities(Collection<UploadBatchConsumerDto> dtos) {
        Collection<UploadBatchConsumer> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

