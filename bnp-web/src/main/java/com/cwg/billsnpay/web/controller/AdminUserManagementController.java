package com.cwg.billsnpay.web.controller;

import com.cwg.billsnpay.domain.AppUser;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.domain.AppGroupDto;
import com.cwg.billsnpay.dto.service.AdminUserDto;
import com.cwg.billsnpay.dto.service.AppUserDtoWrapper;
import com.cwg.billsnpay.service.gen.AppGroupService;
import com.cwg.billsnpay.service.main.XAdminService;
import com.cwg.billsnpay.service.main.XUserService;
import lombok.Getter;
import lombok.Setter;
import org.primefaces.context.RequestContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.inject.Inject;
import java.util.List;
import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 01 23,2017 2:59 PM
 */

@PreAuthorize("hasRole('" + AppConstant.RoleConstant.ROLE_SYS_ADMIN + "')")
@Component
@Scope("view")
public class AdminUserManagementController extends  AbstractBaseBackingBean {


    @Inject
    private XUserService xUserService;

    @Inject
    private XAdminService xAdminService;

    @Getter@Setter
    private List<AppUserDtoWrapper> sysUsers;

    @Getter@Setter
    private AdminUserDto userToCreate;

    @Getter@Setter
    List<AppGroupDto> userGroups;

    @Getter@Setter
    private List<AppUserDtoWrapper> filteredUsers;

    @Inject
    private AppGroupService appGroupService;


    private Logger LOGGER = LoggerFactory.getLogger(AdminUserManagementController.class);


    public void createNewAdminUser(){

        LOGGER.debug("user to create is {} ", userToCreate);
        if(userToCreate != null){
            //make sure user doesn't already exist
           Optional<AppUser> found =
                   xUserService.findOneByEmail(userToCreate.getEmail());

            if(found.isPresent()){
                //throw user already exists
                addErrorMessage("user with the email already exists ", userToCreate.getEmail());

            }else{

               Optional<AppUser> createdUser =
                       xAdminService.createAdminUser(userToCreate, currentUser());

                if(createdUser.isPresent()){
                    //successfully created user
                    LOGGER.debug("successfully created user");
                    addSuccessMessage("Successfully created User");
                    //call java script here to close the modal
                    RequestContext context = RequestContext.getCurrentInstance();
                    context.execute("closeModal();");
                }else{

                    addErrorMessage("Could not create the user at this moment");
                    LOGGER.error("was not able to create the user for some unknown reason");
                }
            }
        }

    }

    @PostConstruct
    public void init(){

       /* LOGGER.debug("init controller");
        if()*/
    }



    public void getAdminUsers(){

        if(userToCreate == null){
            userToCreate = new AdminUserDto();
        }

        //init the user to create
       // userToCreate = new AdminUserDto();

        LOGGER.debug("about to get all the admin users");


        sysUsers = xUserService.findSystemAdminUsers();

        LOGGER.debug("finding all usergroups which are not showBillerInfo or consumer");

        userGroups = appGroupService.getAllSystemGroups();


    }
}
