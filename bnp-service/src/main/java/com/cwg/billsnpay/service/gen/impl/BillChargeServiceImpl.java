package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.BillCharge;
import com.cwg.billsnpay.dto.domain.BillChargeDto;
import com.cwg.billsnpay.repository.BillChargeRepository;
import com.cwg.billsnpay.service.gen.BillChargeService;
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
public class BillChargeServiceImpl extends AbstractServiceImpl<BillCharge, String> implements BillChargeService{

    private static final Logger LOGGER = LoggerFactory.getLogger(BillChargeServiceImpl.class);

    @Inject
    private BillChargeRepository repository;

    public BillChargeServiceImpl() {
        super(BillCharge.class);
    }

    @Override
    public BillChargeRepository getRepository() {
        return repository;
    }

    public BillCharge findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public BillCharge getNewWithDefaults() {
        return new BillCharge();
    }

    @Override
    public BillChargeDto entity2DTO(BillCharge entity) {

        BillChargeDto dto
                = BillChargeDto
                .builder()
        
            .id(entity.getId())
                            .billId(entity.getBill().getId())
                    .chargeId(entity.getCharge().getId())
                                                            .build();
        return dto;

    }

    @Override
    public Collection<BillChargeDto> entities2DTOs(Collection<BillCharge> entities) {
        Collection<BillChargeDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public BillCharge dto2Entity(BillChargeDto dto) {
        BillCharge one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<BillCharge> dtos2Entities(Collection<BillChargeDto> dtos) {
        Collection<BillCharge> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

