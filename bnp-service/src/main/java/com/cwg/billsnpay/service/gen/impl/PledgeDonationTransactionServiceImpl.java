package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.PledgeDonationTransaction;
import com.cwg.billsnpay.dto.domain.PledgeDonationTransactionDto;
import com.cwg.billsnpay.repository.PledgeDonationTransactionRepository;
import com.cwg.billsnpay.service.gen.PledgeDonationTransactionService;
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
public class PledgeDonationTransactionServiceImpl extends AbstractServiceImpl<PledgeDonationTransaction, String>
        implements PledgeDonationTransactionService{

    private static final Logger LOGGER = LoggerFactory.getLogger(PledgeDonationTransactionServiceImpl.class);

    @Inject
    private PledgeDonationTransactionRepository repository;

    public PledgeDonationTransactionServiceImpl() {
        super(PledgeDonationTransaction.class);
    }

    @Override
    public PledgeDonationTransactionRepository getRepository() {
        return repository;
    }

    public PledgeDonationTransaction findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public PledgeDonationTransaction getNewWithDefaults() {
        return new PledgeDonationTransaction();
    }

    @Override
    public PledgeDonationTransactionDto entity2DTO(PledgeDonationTransaction entity) {

        PledgeDonationTransactionDto dto
                = PledgeDonationTransactionDto
                .builder()
        
            .id(entity.getId())
                .status(entity.getStatus())
                .billTransactionId(entity.getBillTransaction().getId())
                .userDonationPledgeId(entity.getUserDonorPledge().getId())
                .build();
        return dto;

    }

    @Override
    public Collection<PledgeDonationTransactionDto> entities2DTOs(Collection<PledgeDonationTransaction> entities) {
        Collection<PledgeDonationTransactionDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public PledgeDonationTransaction dto2Entity(PledgeDonationTransactionDto dto) {
        PledgeDonationTransaction one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<PledgeDonationTransaction> dtos2Entities(Collection<PledgeDonationTransactionDto> dtos) {
        Collection<PledgeDonationTransaction> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

