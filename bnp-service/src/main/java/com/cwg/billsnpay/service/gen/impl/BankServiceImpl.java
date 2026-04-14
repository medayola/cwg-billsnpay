package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.Bank;
import com.cwg.billsnpay.dto.domain.BankDto;
import com.cwg.billsnpay.repository.BankRepository;
import com.cwg.billsnpay.service.gen.BankService;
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
public class BankServiceImpl extends AbstractServiceImpl<Bank, String> implements BankService{

    private static final Logger LOGGER = LoggerFactory.getLogger(BankServiceImpl.class);

    @Inject
    private BankRepository repository;

    public BankServiceImpl() {
        super(Bank.class);
    }

    @Override
    public BankRepository getRepository() {
        return repository;
    }

    public Bank findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public Bank getNewWithDefaults() {
        return new Bank();
    }

    @Override
    public BankDto entity2DTO(Bank entity) {

        BankDto dto
                = BankDto
                .builder()
        
            .id(entity.getId())
                
            .name(entity.getName())
        
            .description(entity.getDescription())
                                                                    .build();
        return dto;

    }

    @Override
    public Collection<BankDto> entities2DTOs(Collection<Bank> entities) {
        Collection<BankDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public Bank dto2Entity(BankDto dto) {
        Bank one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<Bank> dtos2Entities(Collection<BankDto> dtos) {
        Collection<Bank> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

