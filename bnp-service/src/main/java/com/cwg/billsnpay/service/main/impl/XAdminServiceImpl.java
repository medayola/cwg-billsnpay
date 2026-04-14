package com.cwg.billsnpay.service.main.impl;

import com.cwg.billsnpay.domain.AlertNotification;
import com.cwg.billsnpay.domain.AppGroup;
import com.cwg.billsnpay.domain.AppUser;
import com.cwg.billsnpay.domain.AppUserType;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.domain.xtras.ID;
import com.cwg.billsnpay.dto.service.AdminUserDto;
import com.cwg.billsnpay.security.domain.XCurrentAppUserDto;
import com.cwg.billsnpay.service.gen.AlertNotificationService;
import com.cwg.billsnpay.service.gen.AppGroupService;
import com.cwg.billsnpay.service.gen.AppUserTypeService;
import com.cwg.billsnpay.service.main.XAdminService;
import com.cwg.billsnpay.service.main.XNotificationService;
import com.cwg.billsnpay.service.main.XUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.inject.Inject;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 01 23,2017 4:46 PM
 */
@Service
public class XAdminServiceImpl implements XAdminService {

    private Logger LOGGER = LoggerFactory.getLogger(XAdminServiceImpl.class);

    @Inject
    private XUserService xUserService;

    @Inject
    private AlertNotificationService alertNotificationService;

    @Inject
    private AppGroupService appGroupService;

    @Inject
    private XNotificationService xNotificationService;

    @Inject
    private AppUserTypeService appUserTypeService;



    @Override
    public Optional<AppUser> createAdminUser(AdminUserDto adminUserDto,
                                             XCurrentAppUserDto xCurrentAppUserDto){

        LOGGER.debug("about to create the user {} ", adminUserDto);

        //find the appgroup selected
       Optional<AppGroup> appGroup =
               appGroupService.findByID(adminUserDto.getAppGroupId());

      Optional<AppUserType> appUserType =
              appUserTypeService.findByID(AppConstant.AppUserType.SYSTEM_ADMIN);


        //create the user
        Optional<AppUser> appUser =
                xUserService.createAppUser(adminUserDto.getEmail(),
                        "$&#@@H9923",null,
                         adminUserDto.getFirstName(),
                             adminUserDto.getMiddleName(),
                                 adminUserDto.getLastName(),
                                    null, null,"",
                                        appGroup.get(),
                                                appUserType.get(),
                                                xCurrentAppUserDto);

        if(!appUser.isPresent()){
            return appUser;
        }
        //send the user a change password notification

        //send notification to the admin user
        String token = ID.generateUUIDString();
        //create a new user login notification

        LOGGER.debug("finished gen token");
        //save the alert notification for new login users
        alertNotificationService.saveNew(AlertNotification.builder()
                .token(token)
                .checksum("checksum")
                .purpose(AppConstant.UserAccountNotificationType.FIRST_TIME_LOGIN.name())
                .valueHolder(appUser.get().getId())
                .status(AppConstant.NEW_ENTITY)
                .build(), xCurrentAppUserDto);


        Map<String, String> optionalData = new HashMap<>();

        LOGGER.debug("finished saving alert");
        // Populate the map with the token, and bill transaction
        optionalData.put(XNotificationServiceImpl.OPTIONAL_DATA_KEY_TOKEN, token);

        // Send User Creation Notification
        xNotificationService.sendNotification(
                AppConstant.NotificationType.SYSTEM_NEW_CONSUMER,
                appUser.get().getId(),
                optionalData);

        LOGGER.debug("sending the notification");

        return appUser;
    }
}
