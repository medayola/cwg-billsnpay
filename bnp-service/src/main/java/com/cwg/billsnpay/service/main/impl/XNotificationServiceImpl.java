package com.cwg.billsnpay.service.main.impl;

import com.cwg.billsnpay.domain.Bill;
import com.cwg.billsnpay.domain.BillNotification;
import com.cwg.billsnpay.domain.BillTransaction;
import com.cwg.billsnpay.domain.NotificationJob;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.api.GenericResponseDto;
import com.cwg.billsnpay.dto.domain.NotificationJobDto;
import com.cwg.billsnpay.dto.service.GenericNotificationDto;
import com.cwg.billsnpay.dto.service.XGenericMailDto;
import com.cwg.billsnpay.security.domain.XCurrentAppUserDto;
import com.cwg.billsnpay.service.gen.BillNotificationService;
import com.cwg.billsnpay.service.gen.NotificationJobService;
import com.cwg.billsnpay.service.main.XNotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.ZonedDateTime;
import java.util.*;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 11 23,2016 4:46 AM
 */

@Service
@Transactional
public class XNotificationServiceImpl implements XNotificationService {

	/*@Value("${notification.port}")
	private int notificationPort;*/

	@Value("${notification.server.url}")
	private String notificationServerUrl;

	@Autowired
	private NotificationJobService notificationJobService;

	@Autowired
	private BillNotificationService billNotificationService;


	public static String OPTIONAL_DATA_KEY_TOKEN = "token";
	public static String OPTIONAL_DATA_KEY_BILL_TRANSACTION_ID = "transactionId";


	private RestTemplate restTemplate;

	public XNotificationServiceImpl(RestTemplateBuilder restTemplateBuilder) {
		this.restTemplate = restTemplateBuilder.build();

	}


	private static Logger LOGGER = LoggerFactory.getLogger(XNotificationServiceImpl.class);

	/**
	 * only call this method when u have finished creating a bill transaction
	 *
	 * @param billTransaction
	 */
	@Override
	@Async
	public void createBillTransactionNotification(BillTransaction billTransaction,
												  XCurrentAppUserDto currentUser,
												  boolean isNewBill) {

		LOGGER.debug("about to create initial job notification for bill transaction {} "
				, billTransaction);

		if (billTransaction != null) {
			//check if bill notification has been created for this, please has do not proceed
			LOGGER.debug("checking if any notification exists for the bill transaction  {} ",
					billTransaction);

			Optional<NotificationJob> billTransactionOptional =
					notificationJobService.getRepository().findByBillTransactionId(billTransaction);


			if (billTransactionOptional.isPresent()) {
				LOGGER.error("bill notification already exists , exiting");
				return;
			}

			//first get the original bill transaction
			Bill billTemplate = billTransaction.getBill();
			//get the bill expired date
			ZonedDateTime expiredDate = billTransaction.getExpiredDate();

			LOGGER.debug("expiry date {} ", expiredDate);
			LOGGER.debug("notification offset {} ", billTemplate.getNotificationOffSet());

			ZonedDateTime notificationStartDate
					= expiredDate.plusDays(-1 * billTemplate.getNotificationOffSet());


			Optional<List<BillNotification>> optionalBillNotifications = billNotificationService.getRepository()
					.findBillNotificationByBillTemplate(billTemplate);

			if (optionalBillNotifications.isPresent()) {

				LOGGER.debug("getting all the available notifications");
				for (BillNotification billNotification : optionalBillNotifications.get()) {

					//TODO // need a way to identify first jobs
					NotificationJob savedJob =
							notificationJobService.saveNew(NotificationJob.builder()
											.notificationType(billNotification.getNotificationType())
											.billTransaction(billTransaction)
											.notificationDate(notificationStartDate)
											.status(AppConstant.NEW_ENTITY)
											.build(),
									currentUser);

					LOGGER.debug("finished saving notification job {} ", savedJob);

				}


				HashMap<String, String> data = new HashMap<>();

				data.put(OPTIONAL_DATA_KEY_BILL_TRANSACTION_ID, billTransaction.getId());

				if(isNewBill){

					//send the user a bill was just added to your account notification
					sendNotification(AppConstant.NotificationType.SYSTEM_NEW_BILL,
							billTransaction.getAppUser().getId(), data);
				}


				LOGGER.debug("sent notification to user for new bill");

			} else LOGGER.error("invalid set up for bill, no bill notification was set up");

		} else {

			LOGGER.error("could not create notification job, transaction was null");
		}

	}

	@Override
	@Async
	public void sendNotification(String notificationType, String consumerId, Map<String, String> optionalData) {

		String billTransactionId = null, token = null;

		if (optionalData.containsKey(OPTIONAL_DATA_KEY_TOKEN))
			token = optionalData.get(OPTIONAL_DATA_KEY_TOKEN);

		if (optionalData.containsKey(OPTIONAL_DATA_KEY_BILL_TRANSACTION_ID))
			billTransactionId = optionalData.get(OPTIONAL_DATA_KEY_BILL_TRANSACTION_ID);

		NotificationJobDto notificationJob =
				NotificationJobDto.builder().notificationTypeId(notificationType)
						.notificationDate(ZonedDateTime.now())
						.billTransactionId(billTransactionId)
						.build();


		GenericNotificationDto genericNotificationDto = new GenericNotificationDto();
		genericNotificationDto.setNotificationJobDto(notificationJob);
		genericNotificationDto.setRecipientUserId(consumerId);
		if (token != null) {

			genericNotificationDto.setToken(token);
		}
		LOGGER.debug("send notification job directly {} ", genericNotificationDto);
		this.send(genericNotificationDto);
	}

	/**
	 * sends a notification job directly to a queue
	 *
	 * @param genericNotificationDto
	 */
	private void send(GenericNotificationDto genericNotificationDto) {

		LOGGER.debug("sending the following notification job for processing immediately {} ",
				genericNotificationDto);


//		String url = String.format("http://localhost:" + notificationPort + "/api/v1/route-manager/sendGenericNotification");
		String url = String.format(notificationServerUrl + "/api/v1/route-manager/sendGenericNotification");

		try{
			String status = restTemplate.postForObject(url, genericNotificationDto, String.class);

			LOGGER.debug("status of sent message is {} ", status);

			LOGGER.debug("finished sending notification job to queue");

		}catch (Exception e){

			LOGGER.error(e.getMessage());
		}

	}

	@Async
	@Override
	public void sendMail(XGenericMailDto xGenericMailDto) throws InterruptedException {
		LOGGER.info("about sending message {}", xGenericMailDto);

		String url = String.format(notificationServerUrl + "/api/v1/route-manager/sendGenericMailAlert");

		sendMail(url, xGenericMailDto);

		return;
	}

	private void sendMail(String url, Object request){
		try {
			LOGGER.debug("about sending message to url {}", url);
			GenericResponseDto status = restTemplate.postForObject(url, request, GenericResponseDto.class);
			LOGGER.debug("status of sent message is {} ", status);
		} catch (Exception e) {
			LOGGER.debug(e.getMessage());
			e.printStackTrace();
		}
	}

	@Async
	@Override
	public void sendMail(ArrayList<XGenericMailDto> xGenericMailDtos) throws InterruptedException {
		LOGGER.info("about sending message {}", xGenericMailDtos);

		String url = String.format(notificationServerUrl + "/api/v1/route-manager/sendMultiGenericMailAlert");

		sendMail(url, xGenericMailDtos);

		return;
	}


}
