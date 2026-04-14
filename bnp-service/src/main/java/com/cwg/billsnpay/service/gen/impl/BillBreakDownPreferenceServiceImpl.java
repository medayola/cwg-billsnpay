package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.BillBreakDownPreference;
import com.cwg.billsnpay.dto.domain.BillBreakDownPreferenceDto;
import com.cwg.billsnpay.repository.BillBreakDownPreferenceRepository;
import com.cwg.billsnpay.service.gen.BillBreakDownPreferenceService;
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
public class BillBreakDownPreferenceServiceImpl extends AbstractServiceImpl<BillBreakDownPreference, String> implements BillBreakDownPreferenceService{

    private static final Logger LOGGER = LoggerFactory.getLogger(BillBreakDownPreferenceServiceImpl.class);

    @Inject
    private BillBreakDownPreferenceRepository repository;

    public BillBreakDownPreferenceServiceImpl() {
        super(BillBreakDownPreference.class);
    }

    @Override
    public BillBreakDownPreferenceRepository getRepository() {
        return repository;
    }

    public BillBreakDownPreference findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public BillBreakDownPreference getNewWithDefaults() {
        return new BillBreakDownPreference();
    }

    @Override
    public BillBreakDownPreferenceDto entity2DTO(BillBreakDownPreference entity) {

        BillBreakDownPreferenceDto dto
                = BillBreakDownPreferenceDto
                .builder()
        
            .id(entity.getId())
                            .billId(entity.getBill().getId())
                    .billBreakDownPreferenceTypeId(entity.getBillBreakDownPreferenceType().getId())
        
            .billBreakDownPreferenceValue(entity.getBillBreakDownPreferenceValue())
                                                            .build();
        return dto;

    }

    @Override
    public Collection<BillBreakDownPreferenceDto> entities2DTOs(Collection<BillBreakDownPreference> entities) {
        Collection<BillBreakDownPreferenceDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public BillBreakDownPreference dto2Entity(BillBreakDownPreferenceDto dto) {
        BillBreakDownPreference one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<BillBreakDownPreference> dtos2Entities(Collection<BillBreakDownPreferenceDto> dtos) {
        Collection<BillBreakDownPreference> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

