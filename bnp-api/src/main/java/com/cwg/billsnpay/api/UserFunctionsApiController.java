package com.cwg.billsnpay.api;

import com.cwg.billsnpay.domain.AppUser;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.api.ApiError;
import com.cwg.billsnpay.dto.api.ApiResponse;
import com.cwg.billsnpay.dto.api.BaseApiController;
import com.cwg.billsnpay.dto.domain.AppUserDetailDto;
import com.cwg.billsnpay.exception.ModelNotFoundException;
import com.cwg.billsnpay.service.gen.AppUserDetailService;
import com.cwg.billsnpay.service.main.XUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.provider.OAuth2Authentication;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 1/15/18 3:15 PM
 * -------------------------------------------------------------
 */
@RestController
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RequestMapping(BaseApiController.BASE_PATH)
public class UserFunctionsApiController extends BaseApiController {

    private static Logger LOGGER = LoggerFactory.getLogger(UserFunctionsApiController.class);

    @Inject private XUserService xUserService;

    @Inject private AppUserDetailService appUserDetailService;

    //security telling users that u need to be a user to use this method
    @PreAuthorize("#oauth2.hasScope('"+ AppConstant.SCOPE.BILLS_N_PAY_USER+"')")
    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(value = USER_DETAILS_PATH, method = RequestMethod.GET)
    public ApiResponse getUserDetails(OAuth2Authentication auth){

        long startTime = System.nanoTime();

        LOGGER.info("****************** User details api start ************************ ");
        boolean isSuccessful = false;

        //call this with the path of the api first to create a response object
        ApiResponse apiResponse = createResponseObject(USER_DETAILS_PATH);

        apiResponse.setRequestSuccessful(false);


            //get the current user name
            String username = (String) auth.getPrincipal();

            try{
                AppUser appUser = xUserService.findByEmailOrPhoneNumber(username);


                LOGGER.debug("found user {}", appUser.getId());

                LOGGER.debug("found user details with id {} ", appUser.getAppUserDetail().getId());

                //actual response object
                AppUserDetailDto appUserDetailDto =
                        appUserDetailService.entity2DTO(appUser.getAppUserDetail());

                LOGGER.debug("after converting it to dto {} ", appUserDetailDto.toString());

                //this is how to add a success object
                apiResponse.setStatusCode(200);

                LOGGER.debug("before setting the response entity");
                //wrap response object around response entity
                apiResponse.setResponseEntity(new ResponseEntity<>(appUserDetailDto,
                        HttpStatus.valueOf(apiResponse.getStatusCode())));
                apiResponse.setRequestSuccessful(true);




            }catch (ModelNotFoundException e){

                LOGGER.error(e.getMessage());
                apiResponse.getApiErrors().addError(
                        ApiError.builder().userMessage(e.getMessage())
                                .developerMessage(e.getMessage())
                                .build());

            } catch (Exception e){

                LOGGER.error(e.getMessage());

                apiResponse.getApiErrors().addError(
                        ApiError.builder().userMessage("Api available at the moment")
                                .developerMessage(e.getMessage())
                                .build());
            }




            apiResponse.setExecutionTime(((double) (System.nanoTime() - startTime) / 1000000000));

        return apiResponse;
    }


}
