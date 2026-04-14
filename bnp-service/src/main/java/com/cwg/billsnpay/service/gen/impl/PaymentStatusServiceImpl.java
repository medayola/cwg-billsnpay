package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.PaymentStatus;
import com.cwg.billsnpay.dto.domain.PaymentStatusDto;
import com.cwg.billsnpay.repository.PaymentStatusRepository;
import com.cwg.billsnpay.service.gen.PaymentStatusService;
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
public class PaymentStatusServiceImpl extends AbstractServiceImpl<PaymentStatus, String> implements PaymentStatusService{

    private static final Logger LOGGER = LoggerFactory.getLogger(PaymentStatusServiceImpl.class);

    @Inject
    private PaymentStatusRepository repository;

    public PaymentStatusServiceImpl() {
        super(PaymentStatus.class);
    }

    @Override
    public PaymentStatusRepository getRepository() {
        return repository;
    }

    public PaymentStatus findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public PaymentStatus getNewWithDefaults() {
        return new PaymentStatus();
    }

    @Override
    public PaymentStatusDto entity2DTO(PaymentStatus entity) {

        PaymentStatusDto dto
                = PaymentStatusDto
                .builder()
        
            .id(entity.getId())
                
            .type(entity.getType())
                                                                    .build();
        return dto;

    }

    @Override
    public Collection<PaymentStatusDto> entities2DTOs(Collection<PaymentStatus> entities) {
        Collection<PaymentStatusDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public PaymentStatus dto2Entity(PaymentStatusDto dto) {
        PaymentStatus one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<PaymentStatus> dtos2Entities(Collection<PaymentStatusDto> dtos) {
        Collection<PaymentStatus> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

