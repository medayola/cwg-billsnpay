package com.app.test;

import com.app.base.NotificationServer;
import com.app.base.notificationmanager.dto.GenericMailDto;
import com.app.base.notificationmanager.dto.GenericSmsDto;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import org.apache.camel.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static com.app.base.notificationmanager.util.MessagingConstant.GENERIC_EMAIL_DIRECT_ENDPOINT;
import static com.app.base.notificationmanager.util.MessagingConstant.GENERIC_SMS_DIRECT_ENDPOINT;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 25, 2016  7:42 AM
 * -------------------------------------------------------------
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = NotificationServer.class)
public class NotificationTest {


	@Produce(uri = GENERIC_EMAIL_DIRECT_ENDPOINT)
	ProducerTemplate sendGenericMailAlertProducerTemplate;

	@Produce(uri = GENERIC_SMS_DIRECT_ENDPOINT)
	ProducerTemplate sendGenericSmsAlertProducerTemplate;

	@Test
	public void contextLoads() {

	}

	@Test
	public void testSendMailForAccountActivation() {

		Exchange exchange = sendGenericMailAlertProducerTemplate.send(new Processor() {
			public void process(Exchange exchange) throws Exception {
				exchange.setPattern(ExchangePattern.InOnly);
				Message inMessage = exchange.getIn();

				final Map<String, String> map = new HashMap<>();
				map.put("firstName", "firstName "+ZonedDateTime.now());
				map.put("billerName", "The Biller Name");


				GenericMailDto genericMailDto = GenericMailDto.builder()
//						.notificationTemplateType(AppConstant.NotificationTemplateType.ACCOUNT_ACTIVATION)
						.notificationTemplateType(AppConstant.NotificationTemplateType.INVOICE)
						.emailBody("this is the email body")
//						.emailRecipients(Arrays.asList("clement.ojo@icloud.com","josiah.adetayo@cwg-plc.com"))
						//.emailRecipients(Arrays.asList("clement.ojo@icloud.com"))
						.emailSubject("Payment Notification")
						.extraObject(map)
						.build();
				inMessage.setBody(genericMailDto);
			}
		});
	}

	@Test
	public void testSendSms() {

		Exchange exchange = sendGenericSmsAlertProducerTemplate.send(new Processor() {
			public void process(Exchange exchange) throws Exception {
				exchange.setPattern(ExchangePattern.InOnly);
				Message inMessage = exchange.getIn();

				GenericSmsDto genericSmsDto
						= GenericSmsDto.builder()
						.messageId("Hakunatata0123")
						.message("THIS IS THE MESSAGE @ "+ ZonedDateTime.now())
						.messageRecipientNo(Arrays.asList("08075511649","08140778866","08053266755",
								"08091871598"))
						.build();

				inMessage.setBody(genericSmsDto);
			}
		});
	}

}
