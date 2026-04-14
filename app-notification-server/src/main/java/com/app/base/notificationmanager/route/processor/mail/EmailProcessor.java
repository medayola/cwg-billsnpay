package com.app.base.notificationmanager.route.processor.mail;

import com.app.base.notificationmanager.dto.GenericMailDto;
import com.app.base.notificationmanager.dto.GenericSmsDto;
import com.app.base.notificationmanager.service.mail.EmailSender;
import com.app.base.notificationmanager.util.MessagingConstant;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.activation.DataHandler;
import javax.activation.FileDataSource;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Map;

import static com.app.base.notificationmanager.route.processor.notification.ProcessGenericNotificationJob.HEADER_SMS_PAYLOAD;
import static com.cwg.billsnpay.domain.xtras.AppConstant.NotificationTemplateType.*;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 21, 2016  7:23 AM
 * -------------------------------------------------------------
 */
@Component
public class EmailProcessor implements Processor {

	private static final Logger LOGGER = LoggerFactory.getLogger(EmailProcessor.class);

	@Value("${email.username}")
	private String contactUsEmailRecipient;

	@Value("${billsnpay.app.url}")
	private String mainAppUrl;

	@Value("${receipt.file.download.path}")
	String receiptFileDownloadPath;

	public static String HEADER_SEND_CUSTOMER_APPRECIATION_MAIL = "header.send.customer.appreciation.mail";

	@Inject
	private EmailSender emailSender;

	@Override
	public void process(Exchange exchange) throws Exception {

		GenericMailDto dto = exchange.getIn().getBody(GenericMailDto.class);
		exchange.getIn().setBody(dto);

		exchange.getOut().setHeader(HEADER_SEND_CUSTOMER_APPRECIATION_MAIL, false);

		if(dto.getSentNotificationDto() != null){
			LOGGER.debug("sent notification dto found adding to header");
			exchange.getOut().setHeader(MessagingConstant.HEADER_SENT_NOTIFICATION_OBJECT,
					dto.getSentNotificationDto());
		}


		LOGGER.debug(" requestDto toString\n {} ", dto);
		String to = "";

		for (String email : dto.getEmailRecipients()) {
			to += email + ",";
		}
		LOGGER.debug("to final {}", to);

		exchange.getOut().setHeader("subject", dto.getEmailSubject());
		exchange.getOut().setHeader("mainAppUrl", mainAppUrl);

		final Map<String, Object> map;

		if (dto.getNotificationTemplateType() == null) {
			//TODO
			//check if
			/**
			 * Please notify the caller that the message is bad...
			 */
			LOGGER.error("NotificationTemplateType cannot be null, dropping entire message");
			throw new IllegalArgumentException("NotificationTemplateType cannot be null");
		}
		switch (dto.getNotificationTemplateType()) {

			case FEEDBACK:
				LOGGER.debug("Case FEEDBACK");

				exchange.getOut().setHeader(FEEDBACK.name(), FEEDBACK.name());
				exchange.getOut().setHeader("subject", "BillsNPay - Feedback form");

				if(to == null || to.equals("")){
					LOGGER.debug("no admin user found, using the default contact us email which is {} ", contactUsEmailRecipient);
					to = contactUsEmailRecipient;
				}

				map = (Map<String, Object>) dto.getExtraObject();

				if (map.containsKey("requesterEmail"))
					exchange.getOut().setHeader("requesterEmail", map.get("requesterEmail").toString());

				if (map.containsKey("requesterMessage"))
					exchange.getOut().setHeader("requesterMessage", map.get("requesterMessage").toString());


				break;
			case CONTACT_US:
				LOGGER.debug("Case CONTACT_US");
				exchange.getOut().setHeader(CONTACT_US.name(), CONTACT_US.name());
				exchange.getOut().setHeader("subject", "BillsNPay - Request from Contact Us Form");

				if(to == null || to.equals("")){
					LOGGER.debug("no admin user found, using the default contact us email which is {} ", contactUsEmailRecipient);
					to = contactUsEmailRecipient;
				}

				map = (Map<String, Object>) dto.getExtraObject();

				if (map.containsKey("requesterName"))
					exchange.getOut().setHeader("requesterName", map.get("requesterName").toString());
				if (map.containsKey("requesterEmail"))
					exchange.getOut().setHeader("requesterEmail", map.get("requesterEmail").toString());

				if (map.containsKey("requesterPhoneNumber"))
					exchange.getOut().setHeader("requesterPhoneNumber", map.get("requesterPhoneNumber").toString());

				if (map.containsKey("requesterSubject"))
					exchange.getOut().setHeader("requesterSubject", map.get("requesterSubject").toString());

				if (map.containsKey("requesterMessage"))
					exchange.getOut().setHeader("requesterMessage", map.get("requesterMessage").toString());


				break;

			case PLEDGE_RECEIPT:
				LOGGER.debug("Case PLEDGE_RECEIPT");
				exchange.getOut().setHeader(PLEDGE_RECEIPT.name(), PLEDGE_RECEIPT.name());
				map = (Map<String, Object>) dto.getExtraObject();


				if (map.containsKey("firstName"))
					exchange.getOut().setHeader("firstName", map.get("firstName").toString());

				if (map.containsKey("amount"))
					exchange.getOut().setHeader("amount", map.get("amount").toString());

				if (map.containsKey("billerName"))
					exchange.getOut().setHeader("billerName", map.get("billerName").toString());

				if (map.containsKey("billName"))
					exchange.getOut().setHeader("billName", map.get("billName").toString());

				if (map.containsKey("pledgeDate"))
					exchange.getOut().setHeader("pledgeDate", map.get("pledgeDate").toString());



				break;

			case SERVICE_OFFLINE_NOTIFICATION:

				LOGGER.debug("Case SERVICE_OFFLINE_NOTIFICATION");

				exchange.getOut().setHeader(SERVICE_OFFLINE_NOTIFICATION.name(), SERVICE_OFFLINE_NOTIFICATION.name());

				map = (Map<String, Object>) dto.getExtraObject();
				if (map.containsKey("firstName"))
					exchange.getOut().setHeader("firstName", map.get("firstName").toString());

				if (map.containsKey("failureReason"))
					exchange.getOut().setHeader("failureReason", map.get("failureReason").toString());

				if (map.containsKey("serviceName"))
					exchange.getOut().setHeader("serviceName", map.get("serviceName").toString());



				break;

			case INVOICE:
				LOGGER.debug("Case INVOICE");
				exchange.getOut().setHeader(INVOICE.name(), INVOICE.name());
				break;

			case PAYMENT_RECEIPT:

				LOGGER.debug("yes --- PAYMENT_RECEIPT");

				exchange.getOut().setHeader(PAYMENT_RECEIPT.name(), PAYMENT_RECEIPT.name());
				map = (Map<String, Object>) dto.getExtraObject();

				String attachedFile = (String) map.get("attachedFile");

				String phoneNumber = (String) map.get("phoneNumber");

				boolean verified = true;

				if(map.containsKey("verified")){

					verified = (boolean)map.get("verified");
				}

				exchange.getOut().setHeader("verified", verified);


				LOGGER.debug("will send appreciation mail to phone number {} ", phoneNumber);

				if(phoneNumber != null){
					//send appreciation mail
					exchange.getOut().setHeader(HEADER_SEND_CUSTOMER_APPRECIATION_MAIL, true);
					exchange.getOut().setHeader("phoneNumber", phoneNumber);
					ArrayList<String> recipientList = new ArrayList<>();
					recipientList.add(phoneNumber);
					GenericSmsDto smsDto = new GenericSmsDto();

					String message = "Thank you for your recent payment on our billsnpay platform.";

					smsDto.setMessage(message);
					smsDto.setMessageRecipientNo(recipientList);
					smsDto.setMessageId("BillsnPay");
					//set the new message as the body
					exchange.getIn().setBody(smsDto);

					LOGGER.debug("sms about to send is {} ", smsDto);

					LOGGER.debug("about to send  appreciation sms to queue  with message '{}' to '{}'", message,
							smsDto.getMessageRecipientNo());

					exchange.getOut().setHeader(HEADER_SMS_PAYLOAD, smsDto);

				}


				final DataHandler dataHandler
						= new DataHandler(new FileDataSource(
						receiptFileDownloadPath + attachedFile));

				exchange.getOut().addAttachment("bill-receipt.pdf", dataHandler);

				if (map.containsKey("firstName"))
					exchange.getOut().setHeader("firstName", map.get("firstName").toString());
				if (map.containsKey("billerName"))
					exchange.getOut().setHeader("billerName", map.get("billerName").toString());

				break;

			case BILLER_ADMIN_CREATION:

				LOGGER.debug("Case BILLER_ADMIN_CREATION case biller admin creation");

				exchange.getOut().setHeader(BILLER_ADMIN_CREATION.name(),
						BILLER_ADMIN_CREATION.name());

				map = (Map<String, Object>) dto.getExtraObject();

				if (map.containsKey("firstName"))
					exchange.getOut().setHeader("firstName", map.get("firstName").toString());


				if (map.containsKey("billerName"))
					exchange.getOut().setHeader("billerName", map.get("billerName").toString());


				break;

			case SETTLEMENT_RECEIPT:

				LOGGER.debug("Case SETTLEMENT_RECEIPT, used to send settlement reports to users in account group");

				exchange.getOut().setHeader(SETTLEMENT_RECEIPT.name(), SETTLEMENT_RECEIPT.name());
				map = (Map<String, Object>) dto.getExtraObject();

				if (map.containsKey("firstName"))
					exchange.getOut().setHeader("firstName", map.get("firstName").toString());


				if (map.containsKey("transactionDetails"))
					exchange.getOut().setHeader("transactionDetails", map.get("transactionDetails"));

				if (map.containsKey("settlementDate"))
					exchange.getOut().setHeader("settlementDate", map.get("settlementDate").toString());

				break;

			case SYSTEM_EMPTY_SETTLEMENT_REPORT:

				LOGGER.debug("Case SYSTEM_EMPTY_SETTLEMENT_REPORT, used to send settlement reports to users in account group");

				exchange.getOut().setHeader(SYSTEM_EMPTY_SETTLEMENT_REPORT.name(), SYSTEM_EMPTY_SETTLEMENT_REPORT.name());
				map = (Map<String, Object>) dto.getExtraObject();

				if (map.containsKey("firstName"))
					exchange.getOut().setHeader("firstName", map.get("firstName").toString());

				if (map.containsKey("settlementDate"))
					exchange.getOut().setHeader("settlementDate", map.get("settlementDate").toString());

				break;
			//added by chidum for settlement reports sent to account department

			case SYSTEM_SETTLEMENT_REPORT:

				LOGGER.debug("Case SYSTEM_SETTLEMENT_REPORT, used to send settlement reports to users in account group");

				exchange.getOut().setHeader(SYSTEM_SETTLEMENT_REPORT.name(), SYSTEM_SETTLEMENT_REPORT.name());
				map = (Map<String, Object>) dto.getExtraObject();

				if (map.containsKey("firstName"))
					exchange.getOut().setHeader("firstName", map.get("firstName").toString());


				if (map.containsKey("summary"))
					exchange.getOut().setHeader("summary", map.get("summary"));

				if (map.containsKey("transactionDetails"))
					exchange.getOut().setHeader("transactionDetails", map.get("transactionDetails"));

				if (map.containsKey("settlementDate"))
					exchange.getOut().setHeader("settlementDate", map.get("settlementDate").toString());

				break;
			//added by chidum for user paid alert
			case CONSUMER_PAID:
				LOGGER.debug("Case CONSUMER_PAID");
				exchange.getOut().setHeader(CONSUMER_PAID.name(), CONSUMER_PAID.name());
				map = (Map<String, Object>) dto.getExtraObject();

				if (map.containsKey("firstName"))
					exchange.getOut().setHeader("firstName", map.get("firstName").toString());

				if (map.containsKey("consumerName"))
					exchange.getOut().setHeader("consumerName", map.get("consumerName").toString());

				if (map.containsKey("paidAmount"))
					exchange.getOut().setHeader("paidAmount", map.get("paidAmount").toString());

				if (map.containsKey("billName"))
					exchange.getOut().setHeader("billName", map.get("billName").toString());

				break;

			case TRANSACTION_ALERT:
				LOGGER.debug("Case TRANSACTION_ALERT");
				exchange.getOut().setHeader(TRANSACTION_ALERT.name(), TRANSACTION_ALERT.name());
				map = (Map<String, Object>) dto.getExtraObject();

				if (map.containsKey("firstName"))
					exchange.getOut().setHeader("firstName", map.get("firstName").toString());

				if (map.containsKey("consumerName"))
					exchange.getOut().setHeader("consumerName", map.get("consumerName").toString());

				if (map.containsKey("paidAmount"))
					exchange.getOut().setHeader("paidAmount", map.get("paidAmount").toString());

				if (map.containsKey("billName"))
					exchange.getOut().setHeader("billName", map.get("billName").toString());

				break;


			case PASSWORD_RESET:
				LOGGER.debug("Case PASSWORD_RESET");
				exchange.getOut().setHeader(PASSWORD_RESET.name(), PASSWORD_RESET.name());
				map = (Map<String, Object>) dto.getExtraObject();
				if (map.containsKey("passwordResetCode"))
					exchange.getOut().setHeader("passwordResetCode", map.get("passwordResetCode").toString());

				if (map.containsKey("requesterFirstName"))
					exchange.getOut().setHeader("requesterFirstName", map.get("requesterFirstName").toString());

				if (map.containsKey("requesterLastName"))
					exchange.getOut().setHeader("requesterLastName", map.get("requesterLastName").toString());

				if (map.containsKey("requesterEncUserId"))
					exchange.getOut().setHeader("requesterEncUserId", map.get("requesterEncUserId").toString());


				break;

			case ACCOUNT_ACTIVATION:
				LOGGER.debug("yes --- ACCOUNT_ACTIVATION");//localhost:9996/complete-registration.srf?token=UG5QPVZ
				exchange.getOut().setHeader(ACCOUNT_ACTIVATION.name(), ACCOUNT_ACTIVATION.name());

				map = (Map<String, Object>) dto.getExtraObject();
				if (map.containsKey("token")) exchange.getOut().setHeader("token", map.get("token").toString());
				if (map.containsKey("firstName"))
					exchange.getOut().setHeader("firstName", map.get("firstName").toString());
				if (map.containsKey("lastName"))
					exchange.getOut().setHeader("lastName", map.get("lastName").toString());

				break;
			case USER_CREATION:
				LOGGER.debug("Case USER_CREATION");
				break;
			case BILL_NEW:
				//TODO: add flag for biller verified
				LOGGER.debug("yes --- BILL_NEW");
				exchange.getOut().setHeader(BILL_NEW.name(), BILL_NEW.name());


				map = (Map<String, Object>) dto.getExtraObject();
				verified = true;

				if(map.containsKey("verified")){

					verified = (boolean)map.get("verified");
				}

				exchange.getOut().setHeader("verified", verified);


				if(map.containsKey("invoice")){
					String invoice = (String) map.get("invoice");
					final DataHandler dataHandler2
							= new DataHandler(new FileDataSource(
							receiptFileDownloadPath + invoice));
					exchange.getOut().addAttachment("new-bill.pdf", dataHandler2);
				}

				if (map.containsKey("billRef")) exchange.getOut().setHeader("billRef", map.get("billRef").toString());
				if (map.containsKey("billRef"))
					exchange.getOut().setHeader("billerName", map.get("billerName").toString());
				if (map.containsKey("firstName"))
					exchange.getOut().setHeader("firstName", map.get("firstName").toString());
				if (map.containsKey("lastName"))
					exchange.getOut().setHeader("lastName", map.get("lastName").toString());

				break;
			case BILL_NOTIFICATION_BEFORE_EXPIRY:
				LOGGER.debug("yes --- BILL_NOTIFICATION_BEFORE_EXPIRY");
				exchange.getOut().setHeader(BILL_NOTIFICATION_BEFORE_EXPIRY.name(),
						BILL_NOTIFICATION_BEFORE_EXPIRY.name());
				break;
			case BILL_NOTIFICATION_AFTER_EXPIRY:
				LOGGER.debug("yes --- BILL_NOTIFICATION_AFTER_EXPIRY");
				exchange.getOut().setHeader(BILL_NOTIFICATION_AFTER_EXPIRY.name(),
						BILL_NOTIFICATION_AFTER_EXPIRY.name());
				break;
		}

		LOGGER.debug("requestDto toString{}", dto);
		exchange.getOut().setHeader("to", to);
		exchange.getOut().setBody(dto.getEmailBody());


	}
}
