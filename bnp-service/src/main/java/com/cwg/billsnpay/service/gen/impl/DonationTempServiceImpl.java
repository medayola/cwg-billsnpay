package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.DonationTemp;
import com.cwg.billsnpay.dto.domain.DonationTempDto;
import com.cwg.billsnpay.repository.DonationTempRepository;
import com.cwg.billsnpay.service.gen.DonationTempService;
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
public class DonationTempServiceImpl extends AbstractServiceImpl<DonationTemp, String> implements DonationTempService{

    private static final Logger LOGGER = LoggerFactory.getLogger(DonationTempServiceImpl.class);

    @Inject
    private DonationTempRepository repository;

    public DonationTempServiceImpl() {
        super(DonationTemp.class);
    }

    @Override
    public DonationTempRepository getRepository() {
        return repository;
    }

    public DonationTemp findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public DonationTemp getNewWithDefaults() {
        return new DonationTemp();
    }

    @Override
    public DonationTempDto entity2DTO(DonationTemp entity) {

        DonationTempDto dto
                = DonationTempDto
                .builder()
            .id(entity.getId())
                .donationAmount(entity.getDonationAmount())
                .email(entity.getEmail())
                .recurrentFlag(entity.getRecurrentFlag())
                .recurrentFrequency(entity.getRecurrentFrequency())
                .phoneNumber(entity.getPhoneNumber())
                .checksum(entity.getChecksum()).build();
        return dto;

    }

    @Override
    public Collection<DonationTempDto> entities2DTOs(Collection<DonationTemp> entities) {
        Collection<DonationTempDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public DonationTemp dto2Entity(DonationTempDto dto) {
        DonationTemp one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<DonationTemp> dtos2Entities(Collection<DonationTempDto> dtos) {
        Collection<DonationTemp> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

