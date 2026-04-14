package com.cwg.billsnpay.web.controller;

import com.cwg.billsnpay.domain.AlertNotification;
import com.cwg.billsnpay.domain.AppUser;
import com.cwg.billsnpay.domain.AppUserDetail;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.security.authproviders.XUserDetailsService;
import com.cwg.billsnpay.security.domain.XCurrentAppUserDto;
import com.cwg.billsnpay.service.main.MobileNumberValidatorService;
import com.cwg.billsnpay.service.main.XConsumerService;
import com.cwg.billsnpay.service.main.XUserService;
import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 11 24,2016 7:51 PM
 */

@Component
@Scope("view")
public class CompleteUserRegistrationController extends AbstractBaseBackingBean {

    private static Logger LOGGER =
            LoggerFactory.getLogger(CompleteUserRegistrationController.class);


    @Autowired
    private XConsumerService xConsumerService;

    @Autowired
    private XUserService xUserService;

    @Autowired
    private XUserDetailsService xUserDetailsService;

    @Getter@Setter
    private AppUserDetail appUserDetail;

    @Getter
    @Setter
    private String email;

    @Getter
    @Setter
    private String phoneNumber;

    @Getter
    @Setter
    private String password;

    @Getter
    @Setter
    private String confirmPassword;

    @Autowired
    private MobileNumberValidatorService mobileNumberValidatorService;

    @Getter@Setter
    private boolean isUserAdmin;


    @Getter
    @Setter
    private String token;

    @PostConstruct
    public void init(){


        LOGGER.debug("initializing the complete user registration controller");

    }

    public void completeUserRegistration(){

        if(password == null || confirmPassword == null ){

            LOGGER.error("no password was added returning with an error");
            FacesMessage message = new FacesMessage("Error",
                    "Registration failed, Specify password");

            FacesContext.getCurrentInstance()
                    .addMessage("completeRegistrationErrors", new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "error", "please specify user password"));
            return;
        }

        if(!password.equals(confirmPassword)){

            FacesMessage message = new FacesMessage("Error",
                    "Passwords do not match");

            FacesContext.getCurrentInstance()
                    .addMessage("completeRegistrationErrors", new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "error", "passwords do not match"));
            LOGGER.error("passwords do not match");
            return;
        }

        if(phoneNumber != null){

            //validate the phone number here
            String validatedPhoneNumber = mobileNumberValidatorService.validate(phoneNumber);

            if(validatedPhoneNumber == null){

                LOGGER.error("phone number is invalid");
                FacesMessage message = new FacesMessage("Error",
                        "Invalid phone number");

                FacesContext.getCurrentInstance()
                        .addMessage("completeRegistrationErrors", new FacesMessage(FacesMessage.SEVERITY_ERROR,
                                "error", "invalid phone number"));

                return;
            }

            //set the phone number to the validated phone number
            this.phoneNumber = validatedPhoneNumber;

        }


        LOGGER.debug("this is the validated phone number {} ", phoneNumber);

       Optional<AppUser> optional =  xConsumerService.completeQuickConsumerRegistration(appUserDetail.getAppUser().getId(),
                phoneNumber, password);

        if(optional.isPresent()){

            LOGGER.debug("registration, successfully completed");

            //login user and redirect to item page
            XCurrentAppUserDto xCurrentAppUserDto = new XCurrentAppUserDto(
                    email, password,
                    appUserDetail.isAccountEnabled(), appUserDetail.isAccountNotExpired(),
                    appUserDetail.isCredentialsNotExpired(), appUserDetail.isAccountNotLocked(),
                    xUserDetailsService.loadGroupAuthorities(appUserDetail.getAppUser().getId()),
                    appUserDetail.getFirstName(), appUserDetail.getLastName(),
                    appUserDetail.getOtherName(), null, null,
                    appUserDetail.getImei(), false,
                    null, appUserDetail.getAppUser().getId(),
                    null, appUserDetail.getPhoneNumber(),
                    null,
                    null,null);
            Authentication auth =
                    new UsernamePasswordAuthenticationToken(xCurrentAppUserDto,
                            null, xCurrentAppUserDto.getAuthorities());

            SecurityContextHolder.getContext().setAuthentication(auth);
            redirect("/app/dashboard.srf");


        }else{

            LOGGER.error("registration failed, please try again");
            FacesMessage message = new FacesMessage("Error",
                    "registration failed");

            FacesContext.getCurrentInstance()
                    .addMessage("completeRegistrationErrors", new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "error", "registration failed, please try again"));
        }



    }



    public void validateToken(){

        //check if the token is null then redirect to login page if it is

        if(token == null){
            LOGGER.error("invalid call token is null");
            FacesMessage message = new FacesMessage("Error",
                    "invalid token");

            FacesContext.getCurrentInstance()
                    .addMessage("loginErrors", new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "error", "invalid token"));

            redirect("/login.srf");
            return;
        }


        LOGGER.debug("about to validate token {} ",token);

        Optional<AlertNotification> alertNotificationOptional =
                xConsumerService.findAlertNotificationByTokenAndPurpose(token,
                           AppConstant.UserAccountNotificationType.FIRST_TIME_LOGIN.name());

        if(alertNotificationOptional.isPresent()){

            LOGGER.debug("valid transaction token, will create user password");
            AlertNotification alertNotification = alertNotificationOptional.get();
            LOGGER.debug("found the following alert notification {}, time to find the user id ",
                    alertNotification);

            Optional<AppUserDetail> optional = xUserService.findByUserId(alertNotification.getValueHolder());

            //dangerous not checking this optional here
            appUserDetail = optional.get();


            //initialize fields
            email = appUserDetail.getAppUser().getEmail();

            if(appUserDetail.getAppUserType() != null){

                if(appUserDetail.getAppUserType().getId().equals(AppConstant.AppUserType.SYSTEM_ADMIN)){

                    isUserAdmin = true;
                }
            }

            phoneNumber = appUserDetail.getPhoneNumber();

        }else{
            LOGGER.debug("invalid token redirect to the login page");
            FacesMessage message = new FacesMessage("Error",
                    "invalid token");

            FacesContext.getCurrentInstance()
                    .addMessage("loginErrors", new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "error", "invalid token"));
            redirect("/login.srf");
        }

    }

}
