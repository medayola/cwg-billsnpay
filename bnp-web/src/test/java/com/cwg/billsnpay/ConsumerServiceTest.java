package com.cwg.billsnpay;

import com.cwg.billsnpay.domain.AlertNotification;
import com.cwg.billsnpay.domain.AppUser;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.service.BillerConsumerUserAccountDto;
import org.junit.Assert;
import org.junit.Test;

import java.util.Optional;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 19, 2016  11:27 PM
 * -------------------------------------------------------------
 */
public class ConsumerServiceTest extends AbstractBaseTest {

	@Test
	public void testCreateConsumerViaService() {

		String loginName = "c@ca.com".toLowerCase();
		// Compose New Consumer Object
		BillerConsumerUserAccountDto consumerUserAccountDto
				= BillerConsumerUserAccountDto.builder()
				.email(loginName)
				.password("1")
				.fileName("")
				.fileType("")
				.firstName("Matthew")
				.lastName("Peace")
				.middleName("")
				.addressLine1("14 Ajose")
				.city("VI")
				.street("14 Ajose")
				.phoneNumber("08037778897")
				.lgaId("39B4FE54530C4A92825EDD521F0425B3")
				.stateId("8AD60D95DD024A8CA12ED28EA6487F6F")
				.build();

		Optional<AppUser> b = consumerService.createConsumerUser(consumerUserAccountDto,
				getXCurrentAppUserDto(loginName, "1"));

		System.err.println("" + (!(b.isPresent()) ? "Consumer Creation Failed" : "Consumer Created"));
		Assert.assertNotNull("Consumer Not Created", b);
	}

	@Test
	public void ddd(){
		System.out.println(passwordEncoder.encode("midas123"));
	}

	@Test
	public void testCreateQuickConsumerViaService() {

		Optional<AppUser> b = consumerService.completeQuickConsumerRegistration("s@a.com", "08092345678", "1");

		System.err.println("" + (!(b.isPresent()) ? "Consumer Creation Failed" : "Consumer Created"));
		Assert.assertNotNull("Consumer Not Created", b);
	}

	@Test
	public void testThatMultipleConsumersDontHaveSameUniqueUserCode() {
	}


	@Test
	public void testThatAlertNotificationIsFoundWithParams() {
//		final Optional<AlertNotification> tokenAndPurpose
//				= alertNotificationService.getRepository()
//				.findByTokenAndPurpose("UG5QPVM", AppConstant.UserAccountNotificationType
//						.FIRST_TIME_LOGIN.name());

		final Optional<AlertNotification> tokenAndPurpose = consumerService.findAlertNotificationByTokenAndPurpose("UG5QPVM", AppConstant.UserAccountNotificationType
				.FIRST_TIME_LOGIN.name());

		Assert.assertNotNull("Consumer Not Created", tokenAndPurpose);
		System.err.println(tokenAndPurpose);
	}


}
