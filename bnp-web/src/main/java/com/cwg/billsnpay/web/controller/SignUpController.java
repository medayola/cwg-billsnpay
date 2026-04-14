package com.cwg.billsnpay.web.controller;

import com.cwg.billsnpay.domain.Biller;
import com.cwg.billsnpay.dto.service.SelfRegistrationDto;
import com.cwg.billsnpay.service.main.XBillerService;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import javax.inject.Inject;
import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 8/29/17 12:50 PM
 */

@Component
@Data
@Scope("view")
public class SignUpController extends AbstractBaseBackingBean{

    private static Logger LOGGER = LoggerFactory.getLogger(SignUpController.class);



    @Inject
    private XBillerService xBillerService;

    private String firstName;
    private String lastName;
    private String businessName;
    private String email;
    private String phoneNumber;


    public void initController(){
        firstName = "";
        lastName = "";
        businessName = "";
        email = "";
        phoneNumber= "";
    }
    public void signUpBiller(){
        LOGGER.debug("about to sign up new Biller");

        try{

            LOGGER.debug("sign up phone number is {} ", phoneNumber);

            Optional<Biller> createdBiller =
                    xBillerService.selfSignUpBiller(SelfRegistrationDto.builder()
                            .businessName(businessName)
                            .email(email)
                            .phoneNumber(phoneNumber)
                            .lastName(lastName)
                            .firstName(firstName)
                            .build());

            if(createdBiller.isPresent()){

                LOGGER.debug("finished signing up a new biller");
                redirect("/signup-success.srf");

            }else{

                addErrorMessage("Can not sign up at the moment");
            }

        }catch (Exception e){
            LOGGER.error(e.getMessage());
            LOGGER.debug("unable to sign up new biller");
            addErrorMessage(e.getMessage());
        }
    }

}
