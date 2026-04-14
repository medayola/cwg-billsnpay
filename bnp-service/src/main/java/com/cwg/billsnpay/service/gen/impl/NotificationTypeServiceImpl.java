package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.NotificationType;
import com.cwg.billsnpay.dto.domain.NotificationTypeDto;
import com.cwg.billsnpay.repository.NotificationTypeRepository;
import com.cwg.billsnpay.service.gen.NotificationTypeService;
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
public class NotificationTypeServiceImpl extends AbstractServiceImpl<NotificationType, String> implements NotificationTypeService{

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationTypeServiceImpl.class);

    @Inject
    private NotificationTypeRepository repository;

    public NotificationTypeServiceImpl() {
        super(NotificationType.class);
    }

    @Override
    public NotificationTypeRepository getRepository() {
        return repository;
    }

    public NotificationType findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public NotificationType getNewWithDefaults() {
        return new NotificationType();
    }

    @Override
    public NotificationTypeDto entity2DTO(NotificationType entity) {

        NotificationTypeDto dto
                = NotificationTypeDto
                .builder()
        
            .id(entity.getId())
                
            .name(entity.getName())
        
            .description(entity.getDescription())
                                                                                    .build();
        return dto;

    }

    @Override
    public Collection<NotificationTypeDto> entities2DTOs(Collection<NotificationType> entities) {
        Collection<NotificationTypeDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public NotificationType dto2Entity(NotificationTypeDto dto) {
        NotificationType one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<NotificationType> dtos2Entities(Collection<NotificationTypeDto> dtos) {
        Collection<NotificationType> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

