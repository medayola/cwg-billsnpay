package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.BillerSettlementPayment;
import com.cwg.billsnpay.dto.domain.BillerSettlementPaymentDto;
import com.cwg.billsnpay.repository.BillerSettlementPaymentRepository;
import com.cwg.billsnpay.service.gen.BillerSettlementPaymentService;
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
public class BillerSettlementPaymentServiceImpl extends AbstractServiceImpl<BillerSettlementPayment, String>
        implements BillerSettlementPaymentService{

    private static final Logger LOGGER = LoggerFactory.getLogger(BillerSettlementPaymentServiceImpl.class);

    @Inject
    private BillerSettlementPaymentRepository repository;

    public BillerSettlementPaymentServiceImpl() {
        super(BillerSettlementPayment.class);
    }

    @Override
    public BillerSettlementPaymentRepository getRepository() {
        return repository;
    }

    public BillerSettlementPayment findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public BillerSettlementPayment getNewWithDefaults() {
        return new BillerSettlementPayment();
    }

    @Override
    public BillerSettlementPaymentDto entity2DTO(BillerSettlementPayment entity) {

        BillerSettlementPaymentDto dto
                = BillerSettlementPaymentDto
                .builder()
        
            .id(entity.getId())
                .billerSettlementId(entity.getBillerSettlement().getId())
                .paymentId(entity.getPayment().getId())
                .calculatedEarnings(entity.getCalculatedEarnings())
                .calculatedProcessingCharge(entity.getCalculatedProcessingCharge())
                .calculatedSettlementAmount(entity.getCalculatedSettlementAmount())
                .build();
        return dto;

    }

    @Override
    public Collection<BillerSettlementPaymentDto> entities2DTOs(Collection<BillerSettlementPayment> entities) {
        Collection<BillerSettlementPaymentDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public BillerSettlementPayment dto2Entity(BillerSettlementPaymentDto dto) {
        BillerSettlementPayment one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<BillerSettlementPayment> dtos2Entities(Collection<BillerSettlementPaymentDto> dtos) {
        Collection<BillerSettlementPayment> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

