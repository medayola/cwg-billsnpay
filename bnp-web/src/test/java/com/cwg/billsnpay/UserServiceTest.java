package com.cwg.billsnpay;

import com.cwg.billsnpay.domain.AppGroup;
import com.cwg.billsnpay.domain.AppGroupRole;
import com.cwg.billsnpay.domain.AppRole;
import com.cwg.billsnpay.domain.AppUser;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import org.junit.Assert;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 01 20,2017 10:08 AM
 */
public class UserServiceTest extends AbstractBaseTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserServiceTest.class);

    @Test
    public void testCreateSysUser(){

        Optional<AppGroup> adminGroup =
                appGroupService.findByID("C03017537E94483982A9DB0C05EF35F3");

        Optional<AppUser> appUser =
                xUserService.createAppUser(AppConstant.ROOT_USER, "bills@123$",null, AppConstant.SYSTEM_ACCOUNT,
                "", "", null, null, "CWG", adminGroup.get(), getXCurrentAppUserDto("a@a.com","1"));

    }


    @Test
    public void testCreateSystemAdminRole(){

        try{

            LOGGER.debug("test create system admin role");

            LOGGER.debug("find group system");


            Optional<AppGroup> adminGroup = appGroupService
                                .findByID("C03017537E94483982A9DB0C05EF35F3");

            AppRole viewRevenueReport = appRoleService.getRepository()
                    .findAppRoleByName(AppConstant.RoleConstant.ROLE_VIEW_REVENUE_DASHBOARD);

                    appGroupRoleService.saveNew( AppGroupRole.builder()
                            .status(AppConstant.NEW_ENTITY)
                            .appGroup(adminGroup.get())
                            .appRole(viewRevenueReport)
                            .build(), getXCurrentAppUserDto("a@a.com","1"));


        }catch (Exception e){

            LOGGER.error(e.getMessage());
        }

    }

    @Test
    public void testCreateGroup(){

        LOGGER.debug("about to create system admin group");

        AppGroup appGroup = AppGroup.builder().name("Platform admin")
                .status(AppConstant.NEW_ENTITY)
                .description("group for platform  admins")
                .hidden(true).build();


       AppGroup createdGroup =
               appGroupService.saveNew(appGroup,getXCurrentAppUserDto("a@a.com","1"));

        Assert.assertNotNull(createdGroup);

        LOGGER.debug("finished creating system admin group");

    }

    @Test
    public void testCreateRole(){

        LOGGER.debug("about to create new system role");


        AppRole appRole = AppRole.builder()
                .name(AppConstant.RoleConstant.ROLE_VIEW_REVENUE_DASHBOARD)
                .status(AppConstant.NEW_ENTITY)
                .description("View revenue dashboard")
                .hidden(true)
                .build();

        appRoleService.saveNew( appRole , getXCurrentAppUserDto("a@a.com",
                "1"));

    }
}
