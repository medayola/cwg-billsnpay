package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.UploadBatchHistory;
import com.cwg.billsnpay.dto.domain.UploadBatchHistoryDto;
import com.cwg.billsnpay.repository.UploadBatchHistoryRepository;
import com.cwg.billsnpay.service.gen.UploadBatchHistoryService;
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
public class UploadBatchHistoryServiceImpl extends AbstractServiceImpl<UploadBatchHistory, String>
        implements UploadBatchHistoryService{

    private static final Logger LOGGER = LoggerFactory.getLogger(UploadBatchHistoryServiceImpl.class);

    @Inject
    private UploadBatchHistoryRepository repository;

    public UploadBatchHistoryServiceImpl() {
        super(UploadBatchHistory.class);
    }

    @Override
    public UploadBatchHistoryRepository getRepository() {
        return repository;
    }

    public UploadBatchHistory findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public UploadBatchHistory getNewWithDefaults() {
        return new UploadBatchHistory();
    }

    @Override
    public UploadBatchHistoryDto entity2DTO(UploadBatchHistory entity) {

        UploadBatchHistoryDto dto
                = UploadBatchHistoryDto
                .builder()
        
            .id(entity.getId())
                .uploadBatchId(entity.getUploadBatch().getId())
                .batchReference(entity.getBatchReference())
                .billTransactionId(entity.getBillTransaction().getId())
                .uploadedDate(entity.getUploadedDate())
                .build();
        return dto;

    }

    @Override
    public Collection<UploadBatchHistoryDto> entities2DTOs(Collection<UploadBatchHistory> entities) {
        Collection<UploadBatchHistoryDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public UploadBatchHistory dto2Entity(UploadBatchHistoryDto dto) {
        UploadBatchHistory one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<UploadBatchHistory> dtos2Entities(Collection<UploadBatchHistoryDto> dtos) {
        Collection<UploadBatchHistory> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

