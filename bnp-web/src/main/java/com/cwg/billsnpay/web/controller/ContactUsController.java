package com.cwg.billsnpay.web.controller;

import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.domain.xtras.ID;
import com.cwg.billsnpay.dto.service.XGenericMailDto;
import com.cwg.billsnpay.service.main.XNotificationService;
import com.cwg.billsnpay.service.main.XUserService;
import com.cwg.billsnpay.web.controller.vm.ContactUsVm;
import lombok.Getter;
import lombok.Setter;
import org.primefaces.context.RequestContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: December 05, 2016  12:26 PM
 * -------------------------------------------------------------
 */
@Component
@Scope("view")
public class ContactUsController extends AbstractBaseBackingBean {


	private static final long serialVersionUID = -9069605677927614869L;

	private static final Logger LOGGER = LoggerFactory.getLogger(ContactUsController.class);

	@Getter
	@Setter
	private ContactUsVm contactUsVm;

	@Inject
	private XUserService xUserService;



	@Inject
	private XNotificationService xNotificationService;

	@PostConstruct
	public void init() {
		LOGGER.debug("about to init");
		initNew();
		LOGGER.debug("completed init");
	}

	private void initNew() {
		contactUsVm = ContactUsVm.builder().build();
	}

	public void saveNew() {

		LOGGER.debug("contactUsVm {}", contactUsVm);
		try {

			LOGGER.debug("find all the system admin users in the system");

			ArrayList<XGenericMailDto> genericMailDtos = new ArrayList<>();


				Map map = new HashMap();
				map.put("requesterPhoneNumber", contactUsVm.getPhone());
				map.put("requesterName", contactUsVm.getName());
				map.put("requesterEmail", contactUsVm.getEmail());
				map.put("requesterSubject", contactUsVm.getSubject());
				map.put("requesterMessage", contactUsVm.getMessage());

				List<String> emailRecipients = new ArrayList<>();
				emailRecipients.add("info@billsnpay.com");

				XGenericMailDto xGenericMailDto =
						XGenericMailDto.builder()
								.emailBody(contactUsVm.getMessage())
								.emailRecipients(emailRecipients)
								.emailSubject(contactUsVm.getSubject())
								.messageId(ID.generateUUIDString())
								.notificationTemplateType(AppConstant.NotificationTemplateType.CONTACT_US)
								.extraObject(map)
								.build();

				genericMailDtos.add(xGenericMailDto);



			//send multiple emails to all system admin
			xNotificationService.sendMail(genericMailDtos);
			addSuccessMessage("Your message has been received we will be in touch. ");
			RequestContext context = RequestContext.getCurrentInstance();
			//call javascript from backing bean
			context.execute("closeModal();");

		} catch (Exception e) {
			e.printStackTrace();
		}
		RequestContext.getCurrentInstance().execute("successSubmit();");
	}
}
