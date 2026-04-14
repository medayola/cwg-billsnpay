package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.ConsumerBillBreakDownPreference;
import com.cwg.billsnpay.dto.domain.ConsumerBillBreakDownPreferenceDto;
import com.cwg.billsnpay.repository.ConsumerBillBreakDownPreferenceRepository;
import com.cwg.billsnpay.service.gen.ConsumerBillBreakDownPreferenceService;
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
public class ConsumerBillBreakDownPreferenceServiceImpl extends AbstractServiceImpl<ConsumerBillBreakDownPreference, String> implements ConsumerBillBreakDownPreferenceService{

    private static final Logger LOGGER = LoggerFactory.getLogger(ConsumerBillBreakDownPreferenceServiceImpl.class);

    @Inject
    private ConsumerBillBreakDownPreferenceRepository repository;

    public ConsumerBillBreakDownPreferenceServiceImpl() {
        super(ConsumerBillBreakDownPreference.class);
    }

    @Override
    public ConsumerBillBreakDownPreferenceRepository getRepository() {
        return repository;
    }

    public ConsumerBillBreakDownPreference findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public ConsumerBillBreakDownPreference getNewWithDefaults() {
        return new ConsumerBillBreakDownPreference();
    }

    @Override
    public ConsumerBillBreakDownPreferenceDto entity2DTO(ConsumerBillBreakDownPreference entity) {

        ConsumerBillBreakDownPreferenceDto dto
                = ConsumerBillBreakDownPreferenceDto
                .builder()
        
            .id(entity.getId())
                            .billBreakDownPreferenceTypeId(entity.getBillBreakDownPreferenceType().getId())
                    .billTransactionId(entity.getBillTransaction().getId())
                    .appUserId(entity.getAppUser().getId())
        
            .billBreakDownPreferenceValue(entity.getBillBreakDownPreferenceValue())
                                                            .build();
        return dto;

    }

    @Override
    public Collection<ConsumerBillBreakDownPreferenceDto> entities2DTOs(Collection<ConsumerBillBreakDownPreference> entities) {
        Collection<ConsumerBillBreakDownPreferenceDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public ConsumerBillBreakDownPreference dto2Entity(ConsumerBillBreakDownPreferenceDto dto) {
        ConsumerBillBreakDownPreference one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<ConsumerBillBreakDownPreference> dtos2Entities(Collection<ConsumerBillBreakDownPreferenceDto> dtos) {
        Collection<ConsumerBillBreakDownPreference> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

