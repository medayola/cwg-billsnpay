package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.NotificationHistory;
import com.cwg.billsnpay.dto.domain.NotificationHistoryDto;
import com.cwg.billsnpay.repository.NotificationHistoryRepository;
import com.cwg.billsnpay.service.gen.NotificationHistoryService;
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
public class NotificationHistoryServiceImpl extends AbstractServiceImpl<NotificationHistory, String> implements NotificationHistoryService{

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationHistoryServiceImpl.class);

    @Inject
    private NotificationHistoryRepository repository;

    public NotificationHistoryServiceImpl() {
        super(NotificationHistory.class);
    }

    @Override
    public NotificationHistoryRepository getRepository() {
        return repository;
    }

    public NotificationHistory findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public NotificationHistory getNewWithDefaults() {
        return new NotificationHistory();
    }

    @Override
    public NotificationHistoryDto entity2DTO(NotificationHistory entity) {

        NotificationHistoryDto dto
                = NotificationHistoryDto
                .builder()
        
            .id(entity.getId())
                            .billTransactionId(entity.getBillTransaction().getId())
                    .notificationTypeId(entity.getNotificationType().getId())
        
            .notificationDate(entity.getNotificationDate())
                                                            .build();
        return dto;

    }

    @Override
    public Collection<NotificationHistoryDto> entities2DTOs(Collection<NotificationHistory> entities) {
        Collection<NotificationHistoryDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public NotificationHistory dto2Entity(NotificationHistoryDto dto) {
        NotificationHistory one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<NotificationHistory> dtos2Entities(Collection<NotificationHistoryDto> dtos) {
        Collection<NotificationHistory> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

