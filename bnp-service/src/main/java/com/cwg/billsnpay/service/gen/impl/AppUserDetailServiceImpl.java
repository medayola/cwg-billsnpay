package com.cwg.billsnpay.service.gen.impl;

import com.cwg.billsnpay.domain.AppUserDetail;
import com.cwg.billsnpay.dto.domain.AppUserDetailDto;
import com.cwg.billsnpay.repository.AppUserDetailRepository;
import com.cwg.billsnpay.service.gen.AppUserDetailService;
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
public class AppUserDetailServiceImpl extends AbstractServiceImpl<AppUserDetail, String> implements AppUserDetailService{

    private static final Logger LOGGER = LoggerFactory.getLogger(AppUserDetailServiceImpl.class);

    @Inject
    private AppUserDetailRepository repository;

    public AppUserDetailServiceImpl() {
        super(AppUserDetail.class);
    }

    @Override
    public AppUserDetailRepository getRepository() {
        return repository;
    }

    public AppUserDetail findByIDWithRef(String id) {
        return repository.findOne(id);
    }

    /******************************
    * Queries and special methods ***************
    **************************************************************************/
    @Override
    public AppUserDetail getNewWithDefaults() {
        return new AppUserDetail();
    }

    @Override
    public AppUserDetailDto entity2DTO(AppUserDetail entity) {



        AppUserDetailDto dto
                = AppUserDetailDto
                .builder()
        
            .id(entity.getId())

                .appCorrespondenceLanguageTypeId((entity.getAppCorrespondenceLanguageType() != null)?
                        entity.getAppCorrespondenceLanguageType().getId() : null)


                    .appCountryId((entity.getAppCountry() != null)? entity.getAppCountry().getId() : null)

                    .appDistrictId((entity.getAppDistrict() != null)? entity.getAppDistrict().getId() : null)

                    .appFilePathId((entity.getAppFilePath() != null)? entity.getAppFilePath().getId() : null)

                    .appPreferredCurrencyTypeId((entity.getAppPreferredCurrencyType() != null)? entity.getAppPreferredCurrencyType().getId() : null)

                    .appUserId((entity.getAppUser() != null)? entity.getAppUser().getId() : null)
                    .appUserTitleId((entity.getAppUserTitle() != null)? entity.getAppUserTitle().getId() : null)
                    .appUserTypeId((entity.getAppUserType() != null)? entity.getAppUserType().getId() : null)
        
            .firstName(entity.getFirstName())
        
            .otherName(entity.getOtherName())
        
            .lastName(entity.getLastName())
        
            .gender(entity.getGender())
        
            .emailConfirmed(entity.isEmailConfirmed())
        
            .passwordChangeRequired(entity.isPasswordChangeRequired())
        
            .phoneNumber(entity.getPhoneNumber())
        
            .phoneNumberConfirmed(entity.isPhoneNumberConfirmed())
        
            .otherPhoneNumber(entity.getOtherPhoneNumber())
        
            .otherPhoneNumberConfirmed(entity.isOtherPhoneNumberConfirmed())
        
            .dateOfBirth(entity.getDateOfBirth())
        
            .twoFactorEnabled(entity.isTwoFactorEnabled())
        
            .tokenValue(entity.getTokenValue())
        
            .tokenExpiryDate(entity.getTokenExpiryDate())
        
            .accountLockedOutEndDate(entity.getAccountLockedOutEndDate())
        
            .accessFailCount(entity.getAccessFailCount())
        
            .securityQuestionStatus(entity.isSecurityQuestionStatus())
        
            .userAddressStatus(entity.isUserAddressStatus())
        
            .securityStamp(entity.getSecurityStamp())
        
            .lockoutReason(entity.getLockoutReason())
        
            .accountEnabled(entity.isAccountEnabled())
        
            .credentialsNotExpired(entity.isCredentialsNotExpired())
        
            .accountNotExpired(entity.isAccountNotExpired())
        
            .accountNotLocked(entity.isAccountNotLocked())
        
            .locale(entity.getLocale())
        
            .imei(entity.getImei())

             .build();

        return dto;

    }

    @Override
    public Collection<AppUserDetailDto> entities2DTOs(Collection<AppUserDetail> entities) {
        Collection<AppUserDetailDto> dtos =
                    entities.stream().map(this::entity2DTO)
                            .collect(Collectors.toCollection(ArrayList::new));
        return dtos;
    }

    @Override
    public AppUserDetail dto2Entity(AppUserDetailDto dto) {
        AppUserDetail one = repository.findOne(dto.getId());
        return one;
    }

    @Override
    public Collection<AppUserDetail> dtos2Entities(Collection<AppUserDetailDto> dtos) {
        Collection<AppUserDetail> entities =
                dtos.stream().map(this::dto2Entity).collect(Collectors.toList());
        return entities;
    }
}

