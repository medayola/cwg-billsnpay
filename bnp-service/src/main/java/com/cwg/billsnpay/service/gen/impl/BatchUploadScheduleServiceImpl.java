package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.BatchUploadSchedule;
import com.cwg.billsnpay.domain.UploadBatch;
import com.cwg.billsnpay.dto.domain.BatchUploadScheduleDto;
import com.cwg.billsnpay.repository.BatchUploadScheduleRepository;
import com.cwg.billsnpay.service.gen.BatchUploadScheduleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: Jan 24, 2017 3:03:49 AM
 * -------------------------------------------------------------
 */
@Service
@Transactional
public class BatchUploadScheduleServiceImpl extends AbstractServiceImpl<BatchUploadSchedule, String>
        implements BatchUploadScheduleService{

    private static final Logger LOGGER = LoggerFactory.getLogger(BatchUploadScheduleServiceImpl.class);

    @Inject
    private BatchUploadScheduleRepository repository;

    public BatchUploadScheduleServiceImpl() {
        super(BatchUploadSchedule.class);
    }

    @Override
    public BatchUploadScheduleRepository getRepository() {
        return repository;
    }

    @Override
    public Optional<BatchUploadSchedule> getLastSuccessfulScheduledUpload(UploadBatch uploadBatch) {

        Pageable pageable = new PageRequest(0, 1);

        Page<BatchUploadSchedule> page =
                repository.getNSuccessfulScheduledUploads(pageable, uploadBatch);

        if(page.getTotalElements() > 0){
            return  Optional.of(page.getContent().get(0));
        }

        return Optional.empty();
    }

    public BatchUploadSchedule findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public BatchUploadSchedule getNewWithDefaults() {
        return new BatchUploadSchedule();
    }

    @Override
    public BatchUploadScheduleDto entity2DTO(BatchUploadSchedule entity) {

        BatchUploadScheduleDto dto
                = BatchUploadScheduleDto
                .builder()
        
            .id(entity.getId())
                .scheduledDate(entity.getScheduledDate())
                .uploadBatchId(entity.getUploadBatch().getId())
                .build();

        return dto;

    }

    @Override
    public Collection<BatchUploadScheduleDto> entities2DTOs(Collection<BatchUploadSchedule> entities) {
        Collection<BatchUploadScheduleDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public BatchUploadSchedule dto2Entity(BatchUploadScheduleDto dto) {
        BatchUploadSchedule one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<BatchUploadSchedule> dtos2Entities(Collection<BatchUploadScheduleDto> dtos) {
        Collection<BatchUploadSchedule> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

