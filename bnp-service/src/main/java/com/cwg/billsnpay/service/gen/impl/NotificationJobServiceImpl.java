package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.NotificationJob;
import com.cwg.billsnpay.dto.domain.NotificationJobDto;
import com.cwg.billsnpay.repository.NotificationJobRepository;
import com.cwg.billsnpay.service.gen.NotificationJobService;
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
public class NotificationJobServiceImpl extends AbstractServiceImpl<NotificationJob, String> implements NotificationJobService{

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationJobServiceImpl.class);

    @Inject
    private NotificationJobRepository repository;

    public NotificationJobServiceImpl() {
        super(NotificationJob.class);
    }

    @Override
    public NotificationJobRepository getRepository() {
        return repository;
    }

    public NotificationJob findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public NotificationJob getNewWithDefaults() {
        return new NotificationJob();
    }

    @Override
    public NotificationJobDto entity2DTO(NotificationJob entity) {

        NotificationJobDto dto
                = NotificationJobDto
                .builder()
        
            .id(entity.getId())
                            .billTransactionId(entity.getBillTransaction().getId())
                    .notificationTypeId(entity.getNotificationType().getId())
        
            .notificationDate(entity.getNotificationDate())
                                                            .build();
        return dto;

    }

    @Override
    public Collection<NotificationJobDto> entities2DTOs(Collection<NotificationJob> entities) {
        Collection<NotificationJobDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public NotificationJob dto2Entity(NotificationJobDto dto) {
        NotificationJob one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<NotificationJob> dtos2Entities(Collection<NotificationJobDto> dtos) {
        Collection<NotificationJob> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

