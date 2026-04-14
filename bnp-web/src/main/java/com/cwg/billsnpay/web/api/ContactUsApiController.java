package com.cwg.billsnpay.web.api;

import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.domain.xtras.ID;
import com.cwg.billsnpay.dto.service.ContactUsApiRequest;
import com.cwg.billsnpay.dto.service.ContactUsApiResponse;
import com.cwg.billsnpay.dto.service.XGenericMailDto;
import com.cwg.billsnpay.service.main.XNotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: 9/12/17 11:27 AM
 * -------------------------------------------------------------
 */
@RestController
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RequestMapping(value = "/api/contact" )
public class ContactUsApiController {

    private static Logger LOGGER = LoggerFactory.getLogger(ContactUsApiController.class);

    @Inject
    private XNotificationService xNotificationService;


    @RequestMapping(value = "/submit", method = RequestMethod.POST)
    public ContactUsApiResponse submitContactUs(@RequestBody ContactUsApiRequest contactUsApiRequest){

        LOGGER.debug("about to submit contact us request {} ", contactUsApiRequest.toString());

        try {

            ArrayList<XGenericMailDto> genericMailDtos = new ArrayList<>();

            Map map = new HashMap();
            map.put("requesterName", contactUsApiRequest.getName());
            map.put("requesterPhoneNumber", contactUsApiRequest.getPhone());
            map.put("requesterEmail", contactUsApiRequest.getEmail());
            map.put("requesterSubject", contactUsApiRequest.getSubject());
            map.put("requesterMessage", contactUsApiRequest.getMessage());

            List<String> emailRecipients = new ArrayList<>();
            emailRecipients.add("info@billsnpay.com");

            XGenericMailDto xGenericMailDto =
                    XGenericMailDto.builder()
                            .emailBody(contactUsApiRequest.getMessage())
                            .emailRecipients(emailRecipients)
                            .emailSubject(contactUsApiRequest.getSubject())
                            .messageId(ID.generateUUIDString())
                            .notificationTemplateType(AppConstant.NotificationTemplateType.CONTACT_US)
                            .extraObject(map)
                            .build();

            genericMailDtos.add(xGenericMailDto);

            xNotificationService.sendMail(genericMailDtos);

            return ContactUsApiResponse.builder().sent("yes").build();
        }
        catch (Exception e){
            e.printStackTrace();
        }

        return null;
    }


}
