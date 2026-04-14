package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.PaymentMethod;
import com.cwg.billsnpay.dto.domain.PaymentMethodDto;
import com.cwg.billsnpay.repository.PaymentMethodRepository;
import com.cwg.billsnpay.service.gen.PaymentMethodService;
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
public class PaymentMethodServiceImpl extends AbstractServiceImpl<PaymentMethod, String> implements PaymentMethodService{

    private static final Logger LOGGER = LoggerFactory.getLogger(PaymentMethodServiceImpl.class);

    @Inject
    private PaymentMethodRepository repository;

    public PaymentMethodServiceImpl() {
        super(PaymentMethod.class);
    }

    @Override
    public PaymentMethodRepository getRepository() {
        return repository;
    }

    public PaymentMethod findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public PaymentMethod getNewWithDefaults() {
        return new PaymentMethod();
    }

    @Override
    public PaymentMethodDto entity2DTO(PaymentMethod entity) {

        PaymentMethodDto dto
                = PaymentMethodDto
                .builder()
        
            .id(entity.getId())
                            .appFilePathId(entity.getAppFilePath().getId())
        
            .name(entity.getName())
        
            .description(entity.getDescription())
        
            .additionalProcessingFeeFlag(entity.isAdditionalProcessingFeeFlag())
        
            .processingFeePercentage(entity.getProcessingFeePercentage())
        
            .processingFeeFlatRateAmount(entity.getProcessingFeeFlatRateAmount())
        
            .callBackUrl(entity.getCallBackUrl())
        
            .paymentProcessorUrl(entity.getPaymentProcessorUrl())
        
            .switchTransactionResponseFieldName(entity.getSwitchTransactionResponseFieldName())
                                                                                    .build();
        return dto;

    }

    @Override
    public Collection<PaymentMethodDto> entities2DTOs(Collection<PaymentMethod> entities) {
        Collection<PaymentMethodDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public PaymentMethod dto2Entity(PaymentMethodDto dto) {
        PaymentMethod one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<PaymentMethod> dtos2Entities(Collection<PaymentMethodDto> dtos) {
        Collection<PaymentMethod> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

