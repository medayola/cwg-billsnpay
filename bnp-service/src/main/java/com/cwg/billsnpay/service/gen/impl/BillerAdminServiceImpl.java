package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.BillerAdmin;
import com.cwg.billsnpay.dto.domain.BillerAdminDto;
import com.cwg.billsnpay.repository.BillerAdminRepository;
import com.cwg.billsnpay.service.gen.BillerAdminService;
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
public class BillerAdminServiceImpl extends AbstractServiceImpl<BillerAdmin, String>
        implements BillerAdminService{

    private static final Logger LOGGER = LoggerFactory.getLogger(BillerAdminServiceImpl.class);

    @Inject
    private BillerAdminRepository repository;

    public BillerAdminServiceImpl() {
        super(BillerAdmin.class);
    }

    @Override
    public BillerAdminRepository getRepository() {
        return repository;
    }

    public BillerAdmin findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public BillerAdmin getNewWithDefaults() {
        return new BillerAdmin();
    }

    @Override
    public BillerAdminDto entity2DTO(BillerAdmin entity) {

        BillerAdminDto dto
                = BillerAdminDto
                .builder()
        
            .id(entity.getId())
                .billerId(entity.getBiller().getId())
                .userId(entity.getAppUser().getId())
                .build();
        return dto;

    }

    @Override
    public Collection<BillerAdminDto> entities2DTOs(Collection<BillerAdmin> entities) {
        Collection<BillerAdminDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public BillerAdmin dto2Entity(BillerAdminDto dto) {
        BillerAdmin one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<BillerAdmin> dtos2Entities(Collection<BillerAdminDto> dtos) {
        Collection<BillerAdmin> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

