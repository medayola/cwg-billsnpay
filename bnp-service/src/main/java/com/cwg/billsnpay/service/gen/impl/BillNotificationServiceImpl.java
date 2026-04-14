package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.BillNotification;
import com.cwg.billsnpay.dto.domain.BillNotificationDto;
import com.cwg.billsnpay.repository.BillNotificationRepository;
import com.cwg.billsnpay.service.gen.BillNotificationService;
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
public class BillNotificationServiceImpl extends AbstractServiceImpl<BillNotification, String> implements BillNotificationService{

    private static final Logger LOGGER = LoggerFactory.getLogger(BillNotificationServiceImpl.class);

    @Inject
    private BillNotificationRepository repository;

    public BillNotificationServiceImpl() {
        super(BillNotification.class);
    }

    @Override
    public BillNotificationRepository getRepository() {
        return repository;
    }

    public BillNotification findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public BillNotification getNewWithDefaults() {
        return new BillNotification();
    }

    @Override
    public BillNotificationDto entity2DTO(BillNotification entity) {

        BillNotificationDto dto
                = BillNotificationDto
                .builder()
        
            .id(entity.getId())
                            .billId(entity.getBill().getId())
                    .notificationTypeId(entity.getNotificationType().getId())
                                                            .build();
        return dto;

    }

    @Override
    public Collection<BillNotificationDto> entities2DTOs(Collection<BillNotification> entities) {
        Collection<BillNotificationDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public BillNotification dto2Entity(BillNotificationDto dto) {
        BillNotification one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<BillNotification> dtos2Entities(Collection<BillNotificationDto> dtos) {
        Collection<BillNotification> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

