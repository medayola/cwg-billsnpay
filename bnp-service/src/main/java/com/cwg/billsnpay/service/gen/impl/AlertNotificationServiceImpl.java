package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.AlertNotification;
import com.cwg.billsnpay.dto.domain.AlertNotificationDto;
import com.cwg.billsnpay.repository.AlertNotificationRepository;
import com.cwg.billsnpay.service.gen.AlertNotificationService;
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
public class AlertNotificationServiceImpl extends AbstractServiceImpl<AlertNotification, String> implements AlertNotificationService{

    private static final Logger LOGGER = LoggerFactory.getLogger(AlertNotificationServiceImpl.class);

    @Inject
    private AlertNotificationRepository repository;

    public AlertNotificationServiceImpl() {
        super(AlertNotification.class);
    }

    @Override
    public AlertNotificationRepository getRepository() {
        return repository;
    }

    public AlertNotification findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public AlertNotification getNewWithDefaults() {
        return new AlertNotification();
    }

    @Override
    public AlertNotificationDto entity2DTO(AlertNotification entity) {

        AlertNotificationDto dto
                = AlertNotificationDto
                .builder()
        
            .id(entity.getId())
                
            .valueHolder(entity.getValueHolder())
        
            .purpose(entity.getPurpose())
        
            .token(entity.getToken())
                                                            .build();
        return dto;

    }

    @Override
    public Collection<AlertNotificationDto> entities2DTOs(Collection<AlertNotification> entities) {
        Collection<AlertNotificationDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public AlertNotification dto2Entity(AlertNotificationDto dto) {
        AlertNotification one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<AlertNotification> dtos2Entities(Collection<AlertNotificationDto> dtos) {
        Collection<AlertNotification> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

