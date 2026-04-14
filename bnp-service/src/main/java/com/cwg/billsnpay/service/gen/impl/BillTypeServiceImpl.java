package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.BillType;
import com.cwg.billsnpay.dto.domain.BillTypeDto;
import com.cwg.billsnpay.repository.BillTypeRepository;
import com.cwg.billsnpay.service.gen.BillTypeService;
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
public class BillTypeServiceImpl extends AbstractServiceImpl<BillType, String> implements BillTypeService{

    private static final Logger LOGGER = LoggerFactory.getLogger(BillTypeServiceImpl.class);

    @Inject
    private BillTypeRepository repository;

    public BillTypeServiceImpl() {
        super(BillType.class);
    }

    @Override
    public BillTypeRepository getRepository() {
        return repository;
    }

    public BillType findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public BillType getNewWithDefaults() {
        return new BillType();
    }

    @Override
    public BillTypeDto entity2DTO(BillType entity) {

        BillTypeDto dto
                = BillTypeDto
                .builder()
        
            .id(entity.getId())
                
            .name(entity.getName())
        
            .description(entity.getDescription())
                                                            .build();
        return dto;

    }

    @Override
    public Collection<BillTypeDto> entities2DTOs(Collection<BillType> entities) {
        Collection<BillTypeDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public BillType dto2Entity(BillTypeDto dto) {
        BillType one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<BillType> dtos2Entities(Collection<BillTypeDto> dtos) {
        Collection<BillType> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

