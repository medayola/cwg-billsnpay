package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.BillCategory;
import com.cwg.billsnpay.dto.domain.BillCategoryDto;
import com.cwg.billsnpay.repository.BillCategoryRepository;
import com.cwg.billsnpay.service.gen.BillCategoryService;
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
public class BillCategoryServiceImpl extends AbstractServiceImpl<BillCategory, String> implements BillCategoryService{

    private static final Logger LOGGER = LoggerFactory.getLogger(BillCategoryServiceImpl.class);

    @Inject
    private BillCategoryRepository repository;

    public BillCategoryServiceImpl() {
        super(BillCategory.class);
    }

    @Override
    public BillCategoryRepository getRepository() {
        return repository;
    }

    public BillCategory findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public BillCategory getNewWithDefaults() {
        return new BillCategory();
    }

    @Override
    public BillCategoryDto entity2DTO(BillCategory entity) {

        BillCategoryDto dto
                = BillCategoryDto
                .builder()
        
            .id(entity.getId())
                
            .parentId(entity.getParentId())
        
            .name(entity.getName())
        
            .description(entity.getDescription())
                                                                    .build();
        return dto;

    }

    @Override
    public Collection<BillCategoryDto> entities2DTOs(Collection<BillCategory> entities) {
        Collection<BillCategoryDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public BillCategory dto2Entity(BillCategoryDto dto) {
        BillCategory one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<BillCategory> dtos2Entities(Collection<BillCategoryDto> dtos) {
        Collection<BillCategory> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

