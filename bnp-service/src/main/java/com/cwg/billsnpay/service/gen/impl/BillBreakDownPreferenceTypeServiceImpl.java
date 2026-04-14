package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.BillBreakDownPreferenceType;
import com.cwg.billsnpay.dto.domain.BillBreakDownPreferenceTypeDto;
import com.cwg.billsnpay.repository.BillBreakDownPreferenceTypeRepository;
import com.cwg.billsnpay.service.gen.BillBreakDownPreferenceTypeService;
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
public class BillBreakDownPreferenceTypeServiceImpl extends AbstractServiceImpl<BillBreakDownPreferenceType, String> implements BillBreakDownPreferenceTypeService{

    private static final Logger LOGGER = LoggerFactory.getLogger(BillBreakDownPreferenceTypeServiceImpl.class);

    @Inject
    private BillBreakDownPreferenceTypeRepository repository;

    public BillBreakDownPreferenceTypeServiceImpl() {
        super(BillBreakDownPreferenceType.class);
    }

    @Override
    public BillBreakDownPreferenceTypeRepository getRepository() {
        return repository;
    }

    public BillBreakDownPreferenceType findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public BillBreakDownPreferenceType getNewWithDefaults() {
        return new BillBreakDownPreferenceType();
    }

    @Override
    public BillBreakDownPreferenceTypeDto entity2DTO(BillBreakDownPreferenceType entity) {

        BillBreakDownPreferenceTypeDto dto
                = BillBreakDownPreferenceTypeDto
                .builder()
        
            .id(entity.getId())
                
            .name(entity.getName())
        
            .description(entity.getDescription())
                                                                            .build();
        return dto;

    }

    @Override
    public Collection<BillBreakDownPreferenceTypeDto> entities2DTOs(Collection<BillBreakDownPreferenceType> entities) {
        Collection<BillBreakDownPreferenceTypeDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public BillBreakDownPreferenceType dto2Entity(BillBreakDownPreferenceTypeDto dto) {
        BillBreakDownPreferenceType one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<BillBreakDownPreferenceType> dtos2Entities(Collection<BillBreakDownPreferenceTypeDto> dtos) {
        Collection<BillBreakDownPreferenceType> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

