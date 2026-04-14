package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.SwitchPaymentResponseTrackJob;
import com.cwg.billsnpay.dto.domain.SwitchPaymentResponseTrackJobDto;
import com.cwg.billsnpay.repository.SwitchPaymentResponseTrackJobRepository;
import com.cwg.billsnpay.service.gen.SwitchPaymentResponseTrackJobService;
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
public class SwitchPaymentResponseTrackJobServiceImpl extends AbstractServiceImpl<SwitchPaymentResponseTrackJob, String> implements SwitchPaymentResponseTrackJobService{

    private static final Logger LOGGER = LoggerFactory.getLogger(SwitchPaymentResponseTrackJobServiceImpl.class);

    @Inject
    private SwitchPaymentResponseTrackJobRepository repository;

    public SwitchPaymentResponseTrackJobServiceImpl() {
        super(SwitchPaymentResponseTrackJob.class);
    }

    @Override
    public SwitchPaymentResponseTrackJobRepository getRepository() {
        return repository;
    }

    public SwitchPaymentResponseTrackJob findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public SwitchPaymentResponseTrackJob getNewWithDefaults() {
        return new SwitchPaymentResponseTrackJob();
    }

    @Override
    public SwitchPaymentResponseTrackJobDto entity2DTO(SwitchPaymentResponseTrackJob entity) {

        SwitchPaymentResponseTrackJobDto dto
                = SwitchPaymentResponseTrackJobDto
                .builder()
        
            .id(entity.getId())
                .retryCount(entity.getRetryCount())
                .switchBillPaymentId(entity.getSwitchBillPayment().getId())
                .status(entity.getStatus())
                .triggerTime(entity.getTriggerTime())
                    .build();
        return dto;

    }

    @Override
    public Collection<SwitchPaymentResponseTrackJobDto> entities2DTOs(Collection<SwitchPaymentResponseTrackJob> entities) {
        Collection<SwitchPaymentResponseTrackJobDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public SwitchPaymentResponseTrackJob dto2Entity(SwitchPaymentResponseTrackJobDto dto) {
        SwitchPaymentResponseTrackJob one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<SwitchPaymentResponseTrackJob> dtos2Entities(Collection<SwitchPaymentResponseTrackJobDto> dtos) {
        Collection<SwitchPaymentResponseTrackJob> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

