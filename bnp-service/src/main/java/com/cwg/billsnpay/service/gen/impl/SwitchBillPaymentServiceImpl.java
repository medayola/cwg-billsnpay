package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.SwitchBillPayment;
import com.cwg.billsnpay.dto.domain.SwitchBillPaymentDto;
import com.cwg.billsnpay.repository.SwitchBillPaymentRepository;
import com.cwg.billsnpay.service.gen.SwitchBillPaymentService;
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
public class SwitchBillPaymentServiceImpl extends AbstractServiceImpl<SwitchBillPayment, String> implements SwitchBillPaymentService{

    private static final Logger LOGGER = LoggerFactory.getLogger(SwitchBillPaymentServiceImpl.class);

    @Inject
    private SwitchBillPaymentRepository repository;

    public SwitchBillPaymentServiceImpl() {
        super(SwitchBillPayment.class);
    }

    @Override
    public SwitchBillPaymentRepository getRepository() {
        return repository;
    }

    public SwitchBillPayment findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public SwitchBillPayment getNewWithDefaults() {
        return new SwitchBillPayment();
    }

    @Override
    public SwitchBillPaymentDto entity2DTO(SwitchBillPayment entity) {

        SwitchBillPaymentDto dto
                = SwitchBillPaymentDto
                .builder()
        
            .id(entity.getId())
                            .paymentMethodId(entity.getPaymentMethod().getId())
        
            .switchTransactionId(entity.getSwitchTransactionId())
        
            .billTransactionRef(entity.getBillTransactionRef())

                .originalAmount(entity.getOriginalAmount())
        
            .requestSwitch(entity.getRequestSwitch())
        
            .switchResponse(entity.getSwitchResponse())
        
            .retryTime(entity.getRetryTime())
        
            .transactionStatus(entity.getTransactionStatus())
                                                            .build();
        return dto;

    }

    @Override
    public Collection<SwitchBillPaymentDto> entities2DTOs(Collection<SwitchBillPayment> entities) {
        Collection<SwitchBillPaymentDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public SwitchBillPayment dto2Entity(SwitchBillPaymentDto dto) {
        SwitchBillPayment one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<SwitchBillPayment> dtos2Entities(Collection<SwitchBillPaymentDto> dtos) {
        Collection<SwitchBillPayment> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

