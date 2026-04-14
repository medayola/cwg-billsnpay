package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.BillDiscountSetting;
import com.cwg.billsnpay.dto.domain.BillDiscountSettingDto;
import com.cwg.billsnpay.repository.BillDiscountSettingRepository;
import com.cwg.billsnpay.service.gen.BillDiscountSettingService;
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
public class BillDiscountSettingServiceImpl extends AbstractServiceImpl<BillDiscountSetting, String> implements BillDiscountSettingService{

    private static final Logger LOGGER = LoggerFactory.getLogger(BillDiscountSettingServiceImpl.class);

    @Inject
    private BillDiscountSettingRepository repository;

    public BillDiscountSettingServiceImpl() {
        super(BillDiscountSetting.class);
    }


    @Override
    public BillDiscountSettingRepository getRepository() {
        return repository;
    }

    public BillDiscountSetting findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public BillDiscountSetting getNewWithDefaults() {
        return BillDiscountSetting.builder().build();
    }

    @Override
    public BillDiscountSettingDto entity2DTO(BillDiscountSetting entity) {

        BillDiscountSettingDto dto
                = BillDiscountSettingDto
                .builder()
        
            .id(entity.getId())
                .active(entity.isActive())
                .discountPercentage(entity.getDiscountPercentage())
                .setUpBy(entity.getSetUpBy().getId())
                .billId(entity.getBill().getId())
                .status(entity.getStatus())

                .build();
        return dto;

    }

    @Override
    public Collection<BillDiscountSettingDto> entities2DTOs(Collection<BillDiscountSetting> entities) {
        Collection<BillDiscountSettingDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public BillDiscountSetting dto2Entity(BillDiscountSettingDto dto) {
        BillDiscountSetting one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<BillDiscountSetting> dtos2Entities(Collection<BillDiscountSettingDto> dtos) {
        Collection<BillDiscountSetting> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

