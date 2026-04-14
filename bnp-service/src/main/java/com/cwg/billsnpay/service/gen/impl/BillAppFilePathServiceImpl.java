package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.BillAppFilePath;
import com.cwg.billsnpay.dto.domain.BillAppFilePathDto;
import com.cwg.billsnpay.repository.BillAppFilePathRepository;
import com.cwg.billsnpay.service.gen.BillAppFilePathService;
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
public class BillAppFilePathServiceImpl extends AbstractServiceImpl<BillAppFilePath, String> implements BillAppFilePathService{

    private static final Logger LOGGER = LoggerFactory.getLogger(BillAppFilePathServiceImpl.class);

    @Inject
    private BillAppFilePathRepository repository;

    public BillAppFilePathServiceImpl() {
        super(BillAppFilePath.class);
    }

    @Override
    public BillAppFilePathRepository getRepository() {
        return repository;
    }

    public BillAppFilePath findByIDWithRef(String id) {
        return repository.findOne(id);
    }


    @Override
    public BillAppFilePathDto entity2DTO(BillAppFilePath entity) {

        BillAppFilePathDto dto
                = BillAppFilePathDto
                .builder()
            .id(entity.getId())
                .billId(entity.getBill().getId())
                .appFilePathId(entity.getAppFilePath().getId())
                .status(entity.getStatus())
                .build();
        return dto;

    }

    @Override
    public Collection<BillAppFilePathDto> entities2DTOs(Collection<BillAppFilePath> entities) {
        Collection<BillAppFilePathDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public BillAppFilePath dto2Entity(BillAppFilePathDto dto) {
        BillAppFilePath one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<BillAppFilePath> dtos2Entities(Collection<BillAppFilePathDto> dtos) {
        Collection<BillAppFilePath> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

