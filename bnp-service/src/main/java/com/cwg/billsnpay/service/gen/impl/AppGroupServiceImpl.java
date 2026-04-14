package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.AppGroup;
import com.cwg.billsnpay.dto.domain.AppGroupDto;
import com.cwg.billsnpay.repository.AppGroupRepository;
import com.cwg.billsnpay.service.gen.AppGroupService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: Nov 26, 2016 9:54:25 AM
 * -------------------------------------------------------------
 */
@Service
@Transactional
public class AppGroupServiceImpl extends AbstractServiceImpl<AppGroup, String> implements AppGroupService{

    private static final Logger LOGGER = LoggerFactory.getLogger(AppGroupServiceImpl.class);

    @Inject
    private AppGroupRepository repository;

    public AppGroupServiceImpl() {
        super(AppGroup.class);
    }

    @Override
    public AppGroupRepository getRepository() {
        return repository;
    }

    public AppGroup findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public AppGroup getNewWithDefaults() {
        return new AppGroup();
    }

    @Override
    public List<AppGroupDto> getAllSystemGroups() {
       return new ArrayList<>(entities2DTOs(repository.findAllSystemGroups()));
    }

    @Override
    public AppGroupDto entity2DTO(AppGroup entity) {

        AppGroupDto dto
                = AppGroupDto
                .builder()
        
            .id(entity.getId())
                
            .name(entity.getName())
        
            .description(entity.getDescription())
        
            .hidden(entity.isHidden())
                                                                            .build();
        return dto;

    }

    @Override
    public Collection<AppGroupDto> entities2DTOs(Collection<AppGroup> entities) {
        Collection<AppGroupDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public AppGroup dto2Entity(AppGroupDto dto) {
        AppGroup one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<AppGroup> dtos2Entities(Collection<AppGroupDto> dtos) {
        Collection<AppGroup> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

