package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.UserDonorPledge;
import com.cwg.billsnpay.dto.domain.UserDonorPledgeDto;
import com.cwg.billsnpay.repository.UserDonorPledgeRepository;
import com.cwg.billsnpay.service.gen.UserDonorPledgeService;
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
public class UserDonorPledgeServiceImpl extends AbstractServiceImpl<UserDonorPledge, String> implements UserDonorPledgeService{

    private static final Logger LOGGER = LoggerFactory.getLogger(UserDonorPledgeServiceImpl.class);

    @Inject
    private UserDonorPledgeRepository repository;

    public UserDonorPledgeServiceImpl() {
        super(UserDonorPledge.class);
    }

    @Override
    public UserDonorPledgeRepository getRepository() {
        return repository;
    }

    public UserDonorPledge findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public UserDonorPledge getNewWithDefaults() {
        return new UserDonorPledge();
    }

    @Override
    public UserDonorPledgeDto entity2DTO(UserDonorPledge entity) {


        UserDonorPledgeDto dto
                = UserDonorPledgeDto
                .builder()
                .currencyId((entity.getCurrency() != null)? entity.getCurrency().getId() : null)
        .currencySymbol((entity.getCurrency() != null) ? entity.getCurrency().getSymbol() : null)
            .id(entity.getId())
                .amount(entity.getAmount())
                .appUserId(entity.getAppUser().getId())
                .lastGeneratedDate(entity.getLastGeneratedDate())
                .nextGenerateDate(entity.getNextGenerateDate())
                .scheduleFrequency(entity.getScheduleFrequency())
                .numberOfPaymentsMade(entity.getNumberOfPaymentsMade())
                .name(entity.getBill().getName())
                .description(entity.getBill().getDescription())
                .numberOfPaymentsPledged(entity.getNumberOfPaymentsPledged())
                .status(entity.getStatus())
                .build();
        return dto;

    }

    @Override
    public Collection<UserDonorPledgeDto> entities2DTOs(Collection<UserDonorPledge> entities) {
        Collection<UserDonorPledgeDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public UserDonorPledge dto2Entity(UserDonorPledgeDto dto) {
        UserDonorPledge one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<UserDonorPledge> dtos2Entities(Collection<UserDonorPledgeDto> dtos) {
        Collection<UserDonorPledge> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

