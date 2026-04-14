package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.AppUserLoginHistory;
import com.cwg.billsnpay.dto.domain.AppUserLoginHistoryDto;
import com.cwg.billsnpay.repository.AppUserLoginHistoryRepository;
import com.cwg.billsnpay.service.gen.AppUserLoginHistoryService;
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
public class AppUserLoginHistoryServiceImpl extends AbstractServiceImpl<AppUserLoginHistory, String> implements AppUserLoginHistoryService{

    private static final Logger LOGGER = LoggerFactory.getLogger(AppUserLoginHistoryServiceImpl.class);

    @Inject
    private AppUserLoginHistoryRepository repository;

    public AppUserLoginHistoryServiceImpl() {
        super(AppUserLoginHistory.class);
    }

    @Override
    public AppUserLoginHistoryRepository getRepository() {
        return repository;
    }

    public AppUserLoginHistory findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public AppUserLoginHistory getNewWithDefaults() {
        return new AppUserLoginHistory();
    }

    @Override
    public AppUserLoginHistoryDto entity2DTO(AppUserLoginHistory entity) {

        AppUserLoginHistoryDto dto
                = AppUserLoginHistoryDto
                .builder()
        
            .id(entity.getId())
                            .appUserId(entity.getAppUser().getId())
        
            .application(entity.getApplication())
        
            .browser(entity.getBrowser())
        
            .loginTime(entity.getLoginTime())
        
            .loginType(entity.getLoginType())
        
            .sessionId(entity.getSessionId())
        
            .logoutTime(entity.getLogoutTime())
        
            .remoteAddress(entity.getRemoteAddress())
        
            .operatingSystem(entity.getOperatingSystem())
        
            .loginUrl(entity.getLoginUrl())
        
            .loginStatus(entity.getLoginStatus())
        
            .loginGeoId(entity.getLoginGeoId())
        
            .loginSuccessful(entity.isLoginSuccessful())
                                                            .build();
        return dto;

    }

    @Override
    public Collection<AppUserLoginHistoryDto> entities2DTOs(Collection<AppUserLoginHistory> entities) {
        Collection<AppUserLoginHistoryDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public AppUserLoginHistory dto2Entity(AppUserLoginHistoryDto dto) {
        AppUserLoginHistory one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<AppUserLoginHistory> dtos2Entities(Collection<AppUserLoginHistoryDto> dtos) {
        Collection<AppUserLoginHistory> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

