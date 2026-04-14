package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.BillPaymentMethodSplitRate;
import com.cwg.billsnpay.dto.domain.BillPaymentMethodSplitRateDto;
import com.cwg.billsnpay.repository.BillPaymentMethodSplitRateRepository;
import com.cwg.billsnpay.service.gen.BillPaymentMethodSplitRateService;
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
public class BillPaymentMethodSplitRateServiceImpl extends AbstractServiceImpl<BillPaymentMethodSplitRate, String> implements BillPaymentMethodSplitRateService{

    private static final Logger LOGGER = LoggerFactory.getLogger(BillPaymentMethodSplitRateServiceImpl.class);

    @Inject
    private BillPaymentMethodSplitRateRepository repository;

    public BillPaymentMethodSplitRateServiceImpl() {
        super(BillPaymentMethodSplitRate.class);
    }

    @Override
    public BillPaymentMethodSplitRateRepository getRepository() {
        return repository;
    }

    public BillPaymentMethodSplitRate findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public BillPaymentMethodSplitRate getNewWithDefaults() {
        return new BillPaymentMethodSplitRate();
    }

    @Override
    public BillPaymentMethodSplitRateDto entity2DTO(BillPaymentMethodSplitRate entity) {

        BillPaymentMethodSplitRateDto dto
                = BillPaymentMethodSplitRateDto
                .builder()
        
            .id(entity.getId())
                            .billId(entity.getBill().getId())
                    .paymentMethodId(entity.getPaymentMethod().getId())
        
            .splitRate(entity.getSplitRate())
                                                            .build();
        return dto;

    }

    @Override
    public Collection<BillPaymentMethodSplitRateDto> entities2DTOs(Collection<BillPaymentMethodSplitRate> entities) {
        Collection<BillPaymentMethodSplitRateDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public BillPaymentMethodSplitRate dto2Entity(BillPaymentMethodSplitRateDto dto) {
        BillPaymentMethodSplitRate one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<BillPaymentMethodSplitRate> dtos2Entities(Collection<BillPaymentMethodSplitRateDto> dtos) {
        Collection<BillPaymentMethodSplitRate> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

