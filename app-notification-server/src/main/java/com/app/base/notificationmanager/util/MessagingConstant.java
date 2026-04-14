package com.app.base.notificationmanager.util;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 20, 2016  5:06 PM
 * -------------------------------------------------------------
 */
public interface MessagingConstant {

	String BASE_PACKAGE = "com.app.base";
	String[] BASE_PACKAGES_ARRAY = new String[]{"com.app.base"};


	//QUEUES
	String GENERIC_EMAIL_DIRECT_ENDPOINT = "direct:sendGenericMailAlert";
	String GENERIC_MULTI_EMAIL_DIRECT_ENDPOINT = "direct:sendMultiGenericMailAlert";
	String DIRECT_SERVICE_CALL_BACK_END_POINT = "direct:serviceCallBackEndpoint";

	String GENERIC_EMAIL_NO_DEFAULT_CONTENT_DIRECT_ENDPOINT = "direct:sendGenericMailAlertNoDefaultContent";
	String GENERIC_SMS_DIRECT_ENDPOINT = "direct:sendGenericSmsAlert";
	String GENERIC_NOTIFICATON_DIRECT_ENDPOINT = "direct:sendGenericNotification";
	String HEADER_SENT_NOTIFICATION_OBJECT = "header.sent.notification.obj";


	interface SmsProviders {
		String TWILIO_SMS_PROVIDER = "Twilio";
		String SMSLIVE247_SMS_PROVIDER = "SmsLive247";
		String KUDI_SMS_PROVIDER = "KudiSms";
	}


}
