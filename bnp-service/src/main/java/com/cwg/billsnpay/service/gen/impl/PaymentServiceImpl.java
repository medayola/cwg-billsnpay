package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.Payment;
import com.cwg.billsnpay.dto.domain.PaymentDto;
import com.cwg.billsnpay.repository.PaymentRepository;
import com.cwg.billsnpay.service.gen.PaymentService;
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
public class PaymentServiceImpl extends AbstractServiceImpl<Payment, String> implements PaymentService{

    private static final Logger LOGGER = LoggerFactory.getLogger(PaymentServiceImpl.class);

    @Inject
    private PaymentRepository repository;

    public PaymentServiceImpl() {
        super(Payment.class);
    }

    @Override
    public PaymentRepository getRepository() {
        return repository;
    }

    public Payment findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public Payment getNewWithDefaults() {
        return new Payment();
    }

    @Override
    public PaymentDto entity2DTO(Payment entity) {

        PaymentDto dto
                = PaymentDto
                .builder()
        
            .id(entity.getId())
                            .billTransactionId(entity.getBillTransaction().getId())
                    .paymentMethodId(entity.getPaymentMethod().getId())
                    .appFilePathId(entity.getAppFilePath().getId())
        
            .amountPaid(entity.getAmountPaid())
        
            .narration(entity.getNarration())
        
            .paymentDate(entity.getPaymentDate())
        
            .paymentReference(entity.getPaymentReference())
                                                            .build();
        return dto;

    }

    @Override
    public Collection<PaymentDto> entities2DTOs(Collection<Payment> entities) {
        Collection<PaymentDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public Payment dto2Entity(PaymentDto dto) {
        Payment one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<Payment> dtos2Entities(Collection<PaymentDto> dtos) {
        Collection<Payment> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

