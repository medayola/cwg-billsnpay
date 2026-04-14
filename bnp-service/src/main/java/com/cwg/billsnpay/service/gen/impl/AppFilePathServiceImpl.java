package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.AppFilePath;
import com.cwg.billsnpay.dto.domain.AppFilePathDto;
import com.cwg.billsnpay.repository.AppFilePathRepository;
import com.cwg.billsnpay.service.gen.AppFilePathService;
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
public class AppFilePathServiceImpl extends AbstractServiceImpl<AppFilePath, String> implements AppFilePathService{

    private static final Logger LOGGER = LoggerFactory.getLogger(AppFilePathServiceImpl.class);

    @Inject
    private AppFilePathRepository repository;

    public AppFilePathServiceImpl() {
        super(AppFilePath.class);
    }

    @Override
    public AppFilePathRepository getRepository() {
        return repository;
    }

    public AppFilePath findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public AppFilePath getNewWithDefaults() {
        return new AppFilePath();
    }

    @Override
    public AppFilePathDto entity2DTO(AppFilePath entity) {

        AppFilePathDto dto
                = AppFilePathDto
                .builder()
        
            .id(entity.getId())
                
            .fileName(entity.getFileName())
        
            .fileType(entity.getFileType())
        
            .verified(entity.isVerified())
                                                                                                    .build();
        return dto;

    }

    @Override
    public Collection<AppFilePathDto> entities2DTOs(Collection<AppFilePath> entities) {
        Collection<AppFilePathDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public AppFilePath dto2Entity(AppFilePathDto dto) {
        AppFilePath one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<AppFilePath> dtos2Entities(Collection<AppFilePathDto> dtos) {
        Collection<AppFilePath> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

