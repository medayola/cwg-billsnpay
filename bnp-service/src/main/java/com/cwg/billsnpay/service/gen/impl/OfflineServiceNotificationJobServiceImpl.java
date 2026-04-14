package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.OfflineServiceNotificationJob;
import com.cwg.billsnpay.dto.domain.OfflineServiceNotificationJobDto;
import com.cwg.billsnpay.repository.OfflineServiceNotificationJobRepository;
import com.cwg.billsnpay.service.gen.OfflineServiceNotificationJobService;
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
public class OfflineServiceNotificationJobServiceImpl extends AbstractServiceImpl<OfflineServiceNotificationJob, String> implements OfflineServiceNotificationJobService{

    private static final Logger LOGGER = LoggerFactory.getLogger(OfflineServiceNotificationJobServiceImpl.class);

    @Inject
    private OfflineServiceNotificationJobRepository repository;

    public OfflineServiceNotificationJobServiceImpl() {
        super(OfflineServiceNotificationJob.class);
    }

    @Override
    public OfflineServiceNotificationJobRepository getRepository() {
        return repository;
    }

    public OfflineServiceNotificationJob findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public OfflineServiceNotificationJob getNewWithDefaults() {
        return new OfflineServiceNotificationJob();
    }

    @Override
    public OfflineServiceNotificationJobDto entity2DTO(OfflineServiceNotificationJob entity) {

        OfflineServiceNotificationJobDto dto
                = OfflineServiceNotificationJobDto
                .builder()
        
            .id(entity.getId())
                .serviceId(entity.getService().getId())
                                                                    .build();
        return dto;

    }

    @Override
    public Collection<OfflineServiceNotificationJobDto> entities2DTOs(Collection<OfflineServiceNotificationJob> entities) {
        Collection<OfflineServiceNotificationJobDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public OfflineServiceNotificationJob dto2Entity(OfflineServiceNotificationJobDto dto) {
        OfflineServiceNotificationJob one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<OfflineServiceNotificationJob> dtos2Entities(Collection<OfflineServiceNotificationJobDto> dtos) {
        Collection<OfflineServiceNotificationJob> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

