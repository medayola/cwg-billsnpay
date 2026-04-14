package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.SentNotification;
import com.cwg.billsnpay.dto.domain.SentNotificationDto;
import com.cwg.billsnpay.repository.SentNotificationRepository;
import com.cwg.billsnpay.service.gen.SentNotificationService;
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
public class SentNotificationServiceImpl extends AbstractServiceImpl<SentNotification, String>
        implements SentNotificationService{

    private static final Logger LOGGER = LoggerFactory.getLogger(SentNotificationServiceImpl.class);

    @Inject
    private SentNotificationRepository repository;

    public SentNotificationServiceImpl() {
        super(SentNotification.class);
    }

    @Override
    public SentNotificationRepository getRepository() {
        return repository;
    }

    public SentNotification findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public SentNotification getNewWithDefaults() {
        return new SentNotification();
    }

    @Override
    public SentNotificationDto entity2DTO(SentNotification entity) {

        SentNotificationDto dto
                = SentNotificationDto
                .builder()
        
            .id(entity.getId())
                .billerId(entity.getBiller().getId())
                .message(entity.getMessage())
                .messageType(entity.getMessageType())
                .notificationPurpose(entity.getNotificationPurpose())
                .notificationStatus(entity.getNotificationStatus())
                .recipientAddress(entity.getRecipientAddress())
                .timeSent(entity.getTimeSent())
                .statusDescription(entity.getStatusDescription())
                .build();

        return dto;

    }

    @Override
    public Collection<SentNotificationDto> entities2DTOs(Collection<SentNotification> entities) {
        Collection<SentNotificationDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public SentNotification dto2Entity(SentNotificationDto dto) {
        SentNotification one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<SentNotification> dtos2Entities(Collection<SentNotificationDto> dtos) {
        Collection<SentNotification> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

