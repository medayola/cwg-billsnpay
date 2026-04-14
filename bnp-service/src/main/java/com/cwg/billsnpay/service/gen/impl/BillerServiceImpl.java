package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.Biller;
import com.cwg.billsnpay.dto.domain.BillerDto;
import com.cwg.billsnpay.repository.BillerRepository;
import com.cwg.billsnpay.service.gen.BillerService;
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
public class BillerServiceImpl extends AbstractServiceImpl<Biller, String> implements BillerService{

    private static final Logger LOGGER = LoggerFactory.getLogger(BillerServiceImpl.class);

    @Inject
    private BillerRepository repository;

    public BillerServiceImpl() {
        super(Biller.class);
    }

    @Override
    public BillerRepository getRepository() {
        return repository;
    }

    public Biller findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public Biller getNewWithDefaults() {
        return new Biller();
    }

    @Override
    public BillerDto entity2DTO(Biller entity) {

        BillerDto dto
                = BillerDto
                .builder()
        
            .id(entity.getId())
                            .bankId(entity.getBank().getId())
                    .appFilePathId(entity.getAppFilePath().getId())
                    .appUserId(entity.getAppUser().getId())
        
            .accountNumber(entity.getAccountNumber())
        
            .name(entity.getName())
        
            .description(entity.getDescription())
                                                                                    .build();
        return dto;

    }

    @Override
    public Collection<BillerDto> entities2DTOs(Collection<Biller> entities) {
        Collection<BillerDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public Biller dto2Entity(BillerDto dto) {
        Biller one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<Biller> dtos2Entities(Collection<BillerDto> dtos) {
        Collection<Biller> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

