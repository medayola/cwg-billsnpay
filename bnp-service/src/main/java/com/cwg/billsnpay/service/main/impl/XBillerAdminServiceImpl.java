package com.cwg.billsnpay.service.main.impl;

import com.cwg.billsnpay.domain.*;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.domain.SentNotificationDto;
import com.cwg.billsnpay.dto.service.CustomBillerAdminDto;
import com.cwg.billsnpay.dto.service.XGenericMailDto;
import com.cwg.billsnpay.exception.UserAlreadyAssignedABillerException;
import com.cwg.billsnpay.security.domain.XCurrentAppUserDto;
import com.cwg.billsnpay.service.gen.AppGroupService;
import com.cwg.billsnpay.service.gen.AppGroupUserService;
import com.cwg.billsnpay.service.gen.BillerAdminService;
import com.cwg.billsnpay.service.main.XBillerAdminService;
import com.cwg.billsnpay.service.main.XNotificationService;
import com.cwg.billsnpay.service.main.XUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.inject.Inject;
import java.util.*;

import static com.cwg.billsnpay.domain.xtras.AppConstant.SentNotificationConstants.NOTIFICATION_TYPE_EMAIL;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 02 10,2017 12:46 PM
 */

@Service
@Transactional
public class XBillerAdminServiceImpl implements XBillerAdminService {

    private static Logger LOGGER = LoggerFactory.getLogger(XBillerAdminServiceImpl.class);

    @Inject
    private XUserService xUserService;

    @Inject
    private XNotificationService xNotificationService;

    @Inject
    private AppGroupService appGroupService;

    @Inject
    private AppGroupUserService appGroupUserService;

    @Inject
    private BillerAdminService billerAdminService;


    @Override
    public List<BillerAdmin> getBillerAdmins(Biller biller) {

        LOGGER.debug("about searching for biller admins for the biller {} ", biller.getId());
        return billerAdminService.getRepository().findBillerAdminByBillerId(biller.getId());
    }

    @Override
    public AppUser removeBillerAdmin(BillerAdmin billerAdmin) {

        LOGGER.debug("about to delete the biller admin from the system");

        //first remove from the group biller
       // xUserService.isUserABiller()

        //second add the group consumer if not exist

        //delete the billerAdmin record

        return null;

    }

    @Override
    public Optional<BillerAdmin> createBillerAdmin(CustomBillerAdminDto customBillerAdminDto, Biller biller, XCurrentAppUserDto xCurrentAppUserDto) throws UserAlreadyAssignedABillerException{

        //find group for  biller admin
        Optional<AppGroup> billerGroup = appGroupService.findByID(AppConstant.GroupConstant.BILLER);


        AppUser appUser = null;

        if(customBillerAdminDto != null && biller !=null){

            LOGGER.debug("about to create user {}  as a biller for the biller {}",
                    customBillerAdminDto.getEmail(), biller.getName());

            boolean userExists = true;

            //check if the user already exists
            Optional<AppUser> foundUser =
                    xUserService.findOneByEmail(customBillerAdminDto.getEmail());

            if(!foundUser.isPresent()){
                userExists = false;


                LOGGER.debug("creating the user as he doesnt exist, for the first time");
                //create the user as a biller since he didnt exist to start with
                Optional<AppUser> createdUser =
                        xUserService.createAppUser(
                                customBillerAdminDto.getEmail(),
                                "",
                                customBillerAdminDto.getPhoneNumber(),
                                customBillerAdminDto.getFirstName(),
                                customBillerAdminDto.getMiddleName(),
                                customBillerAdminDto.getLastName(),
                                "",
                                "",
                                "",
                        billerGroup.get(),
                        xCurrentAppUserDto);

                //send user activation email
                xUserService.sendNewUserActivationEmail(createdUser.get(), xCurrentAppUserDto);

                appUser = createdUser.get();

            }else{

                userExists = true;
                LOGGER.debug("found the previously created user {} ", foundUser.get().getEmail());
                appUser = foundUser.get();
            }

            //either user is a customer already or just a biller in the system
            if(userExists){

                if(appUser != null){

                    //1. check if the user has already been added to a biller account, if so throw an error

                    LOGGER.debug("user previously exists confirming user group has biller or not");

                    List<AppGroupUser> foundAppGroupUsers = appGroupUserService.getRepository().findAppGroupUserByAppGroupUser(appUser.getId(),
                            billerGroup.get().getId());

                    if(foundAppGroupUsers.size() < 1){

                        LOGGER.debug("user currently not assigned to any biller will add the biller group to the user");
                        appGroupUserService.saveNew(AppGroupUser.builder()
                                .status(AppConstant.NEW_ENTITY)
                                .appUser(appUser)
                                .appGroup(billerGroup.get())
                                .build(),
                                xCurrentAppUserDto);

                    }else{
                        LOGGER.error("user already belongs to a biller");
                        throw new UserAlreadyAssignedABillerException("user can only belong to one biller at at time");
                    }

                }

            }

            //lastly save the user as an admin in the system

            LOGGER.debug("creating a biller admin record");
            BillerAdmin createdBillerAdmin = billerAdminService.saveNew(BillerAdmin.builder()
                            .status(AppConstant.NEW_ENTITY)
                            .appUser(appUser)
                            .biller(biller)
                            .build(),

                    xCurrentAppUserDto);

            //send email to user notifying that he has been created as a biller admin on the bills and pay platform


            try{

                LOGGER.debug("about to send notification mail");
                Map<String, Object> extraObject = new HashMap<>();

                extraObject.put("billerName",biller.getName());
                extraObject.put("firstName", customBillerAdminDto.getFirstName());

                LOGGER.debug("Finished building the Extra Object Map{}", extraObject);

                List<String> mailRecipient = new ArrayList<>();
                mailRecipient.add(customBillerAdminDto.getEmail());

                SentNotificationDto sentNotificationDto
                        = SentNotificationDto.builder()
                        .recipientAddress(mailRecipient.toString())
                        .billerId( biller.getId())
                        .notificationPurpose("Biller Admin Creation")
                        .messageType(NOTIFICATION_TYPE_EMAIL)
                        .build();


                //hardcoded email notification

                XGenericMailDto xGenericMailDto = XGenericMailDto.builder()
                        .messageId("ebpp")
                        .countryId("")
                        .emailBody("Dear Customer, ")
                        .sentNotificationDto(sentNotificationDto)
                        .emailSubject("Biller Admin Creation")
                        .emailRecipients(mailRecipient)
                        .extraObject(extraObject)
                        .notificationTemplateType(AppConstant.NotificationTemplateType.BILLER_ADMIN_CREATION)
                        .build();

                xNotificationService.sendMail(xGenericMailDto);
                LOGGER.debug("finished sending notification Service");

            }catch (Exception e){
                LOGGER.error("unable to send notification for the biller admin addition");
                LOGGER.error(e.getMessage());
            }




            return Optional.of(createdBillerAdmin);

        }

        return Optional.empty();


    }
}
