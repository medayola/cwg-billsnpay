package com.cwg.billsnpay;

import com.cwg.billsnpay.domain.*;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.domain.xtras.ID;
import com.cwg.billsnpay.dto.domain.*;
import com.cwg.billsnpay.dto.service.BillerConsumerUserAccountDto;
import com.cwg.billsnpay.dto.service.CustomBillDto;
import com.cwg.billsnpay.dto.service.UploadedBillTemplateDto;
import com.cwg.billsnpay.dto.service.UploadedFileRowDto;
import org.junit.Assert;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.test.context.support.WithMockUser;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 16, 2016  9:46 PM
 * -------------------------------------------------------------
 */
public class BillerServiceTest extends AbstractBaseTest {

	private static final Logger LOGGER = LoggerFactory.getLogger(BillerServiceTest.class);



	@Test
	public void contextLoads() {

	}

	@Test
	public void test_checkOrder(){

		Optional<Service> foundService =
				serviceService.findByID("0AA31E56388541A5ACE80E2F1354ACCB");

		LOGGER.debug("service is found here");

		if(foundService.isPresent()){

			List<ServicePredefinedInput> servicePredefinedInputs =
					servicePredefinedInputService.getRepository().findByService(foundService.get());

			LOGGER.debug("service predefined inputs");

			//check the order
			for(ServicePredefinedInput servicePredefinedInput : servicePredefinedInputs){

				LOGGER.debug("description - {} ", servicePredefinedInput.getAmountDescription());
			}

		}

		LOGGER.debug("after finding service");
	}


	@Test
	public void test_check(){

		BigDecimal amount = new BigDecimal(34617.77);
		amount = amount.multiply(new BigDecimal(100));

		DecimalFormat decimalFormat = new DecimalFormat("#");


		//long converted = (long)(amount.doubleValue() * 100);

		LOGGER.debug("converted amount {}" , decimalFormat.format(amount));

	}

	@Test
	public void testGenQrCode(){

		String url = "https://www.billsnpay.com/make-a-donation.srf?billerId=C35AFD73B9D147BEA2D6E0675D0B1AAF";

		qrGenService.generateCodeForUrl(url);


	}

	@Test
	//@Transactional
//	@Rollback(true)
	public void testBillIsCreatedService() {

		/*
			1. Build two DTOs. BillDto, and BillItemDtos
			2. Build a CustomBillDto comprising of the two DTOs and Biller Id
			   Bill Category Id, Charge Id
			3. Call the xBillService to create the bill
		 */

		String chargeId = "F3579D72D6E74970B18BDE94F238CBF5";

		BillDto billDto = BillDto.builder()
				.billCategoryId("4433DA8F6DB947A6BE6D55411C3C1F15")
				.billerId("1DF1968B54E34DEF8F753CE656DFE9AF")
				.processingFeeBurdenBearerTypeId(AppConstant.ProcessingFeeBurdenBearerType.CONSUMER)
				.billTypeId(AppConstant.BillType.STATIC)
				.billNotificationFrequency(2)
				.name("Neighborhood Charges")
				.description("Neighborhood and Security Fees")
				.recurrentFlag(false)
				.allowPartialPayment(true)
				.notificationOffSet(4)
				.build();


		// Create a Set of Bill Items
		List<BillItemDto> billItemDtos = new ArrayList<>();

		// Create an Array of Bill Items Name, Description
		String[][] billItemArr = {{"Security", "Security Levy"}
				, {"Building Repainting", "Building Repainting Fee"}};

		// Iterate through, create the Bill Items, and add to a Set
		for (String[] bI : billItemArr)
			billItemDtos.add(BillItemDto.builder()
					.name(bI[0])
					.description(bI[1])
					.amount(new BigDecimal(Math.random() * 10000.0))
					.build());

		String[] chargeArr = {"B94E8DBE4A584ADD8B5200576B663FBE"};

		List<ChargeDto> chargeDtoList = new ArrayList<>();

		// 3. Iterate through, create the Bill Items, and add to a Set
		for (String cA : chargeArr)
			chargeDtoList.add(ChargeDto.builder()
					.id(cA)
					//.hidden(Boolean.valueOf(cA[1]).booleanValue())
					.build());

		CustomBillDto customBillDto = CustomBillDto.builder()
				.billDto(billDto)
				.billItemDto(billItemDtos)
				.chargeDto(chargeDtoList)
				.minimumPercentageForFirstInstallment(80.0f)
				.notificationOffset(2)
				.smsNotificationEnabled(true)
				.build();

		Optional<Bill> billOptional = xBillService.createBill(customBillDto, getXCurrentAppUserDto("b@b.com", "1"));

		// Persist the bill Items
		//List<BillItem> billItemList = billItemService.saveNew(billItems, getXCurrentAppUserDto("a@a.com", "1"));
		System.err.println("" + ((billOptional.isPresent())
				? "Bill Created"
				: "Bill Failed Creation"));
		Assert.assertNotNull("Bill Not Created", billOptional.get());


	}
	@Test
	public void testBillIsUpdatedService() {

		/*
			1. Build two DTOs. BillDto, and BillItemDtos
			2. Build a CustomBillDto comprising of the two DTOs and Biller Id
			   Bill Category Id, Charge Id
			3. Call the xBillService to create the bill
		 */

		String chargeId = "F3579D72D6E74970B18BDE94F238CBF5";

		   	Optional<Bill> bill = billService.findByID("745313BFB18449CCB5975EB87C9FD65D");
		    	bill.get().setBillCategory(billCategoryService.findByID("4433DA8F6DB947A6BE6D55411C3C1F15").get());
				bill.get().setBiller(billerService.findByID("1DF1968B54E34DEF8F753CE656DFE9AF").get());
				bill.get().setProcessingFeeBurdenBearerType(processingFeeBurdenBearerTypeService.findByID(AppConstant.ProcessingFeeBurdenBearerType.CONSUMER).get());
				bill.get().setBillType(billTypeService.findByID(AppConstant.BillType.STATIC).get());
				bill.get().setBillNotificationFrequency(2);
				bill.get().setName("Tenancy Charge");
				bill.get().setDescription("Security Fees");
				bill.get().setRecurrentFlag(false);
				bill.get().setAllowPartialPayment(false);
				bill.get().setNotificationOffSet(4);



		// Fetch all Bill Items for the particular Bill
		List<BillItemDto> billItemDtos = (List<BillItemDto>) billItemService.entities2DTOs(
				(billItemService.getRepository().findByBill(bill.get())).get()
		);

		System.err.println("Found " + billItemDtos.size());

		// 3. Fetch the charges
		List<ChargeDto> chargeDtoList = (List<ChargeDto>)chargeService.entities2DTOs(
				billChargeService.getRepository().findChargeByBillTemplate(bill.get()).get()
		);

		System.err.println("Found Charges "+chargeDtoList.size());

		CustomBillDto customBillDto = CustomBillDto.builder()
				.billDto(billService.entity2DTO(bill.get()))
				.billItemDto(billItemDtos)
				.chargeDto(chargeDtoList)
				.minimumPercentageForFirstInstallment(80.0f)
				.notificationOffset(2)
				.smsNotificationEnabled(true)
				.build();

		Optional<Bill> billOptional = xBillService.updateBillTemplate(customBillDto, getXCurrentAppUserDto("b@b.com", "1"));

		System.err.println("" + ((billOptional.isPresent())
				? "Bill Created"
				: "Bill Failed Creation"));
		Assert.assertNotNull("Bill Not Created", billOptional.get());


	}

	@Test
	public void ccc(){
		Optional<Bill> bill = billService.findByID("71C1B4714884491E944637B92AB7AA6F");
		System.out.println(bill.get());
	}
	@Test
	//@Transactional
//	@Rollback(true)
	public void testBillIsCreated() {

		/**
		 * Create a bill
		 * create bill line items
		 *
		 */

		// The Biller BRANCA has the ID -- 1DF1968B54E34DEF8F753CE656DFE9AF
		Optional<Biller> biller = billerService.findByID("1DF1968B54E34DEF8F753CE656DFE9AF");
		// The Bill Category has the ID -- 4433DA8F6DB947A6BE6D55411C3C1F15
		Optional<BillCategory> billCategory = billCategoryService.findByID("4433DA8F6DB947A6BE6D55411C3C1F15");

		// The Biller BRANCA has the ID -- 1DF1968B54E34DEF8F753CE656DFE9AF

		// The Bill Category has the ID -- 4433DA8F6DB947A6BE6D55411C3C1F15
		/*Optional<BillCategory> billCategory = billCategoryService.findByID("4433DA8F6DB947A6BE6D55411C3C1F15");


		Bill bill = Bill.builder()
				.billCategory(billCategory.get())
				.biller(biller.get())
				.name("JSS 2")
				.billNotificationFrequency(2)
				.recurrentFlag(false)
				.status(AppConstant.NEW_ENTITY)
				.build();

		// Create a Bill Set
		Bill b = billService.saveNew(bill, getXCurrentAppUserDto("a@a.com", "1"));
		System.err.println("" + ((b == null) ? "Bill Creation Failed" : "Bill Created"));

		//Create the Set of Bill Items
		//1. Create a Set of Bill Items
		List<BillItem> billItems = new ArrayList<>();

		// 2. Create an Array of Bill Items Name, Description
		String[][] billItemArr = {{"PTA", "PTA Fee"}
				, {"Tuition", "Tuition Fee"}
				, {"Excursion", "Excursion to Disney World"}};

		// 3. Iterate through, create the Bill Items, and add to a Set
		for (String[] bI : billItemArr)
			billItems.add(BillItem.builder()
					.name(bI[0])
					.description(bI[1])
					.amount(new BigDecimal(Math.random() * 10000.0))
					.status(AppConstant.NEW_ENTITY)
					.uuid(UUID.randomUUID().toString())
					.bill(b)
					.build());

		// 4. Persist the bill Items
		List<BillItem> billItemList = billItemService.saveNew(billItems, getXCurrentAppUserDto("a@a.com", "1"));
		System.err.println("" + ((billItemList != null
				&& !billItemList.isEmpty())
				? "Bill Items Created"
				: "Bill Items Failed Creation"));
		Assert.assertNotNull("Bill Item(s) Not Created", billItemList);*/


	}

	@Test
	public void testCreateBillCategory() {

		BillCategory billCategory = BillCategory.builder()
				.checksum("checksum")
				.description("AQUA Water Supply Bill")
				.name("Water Supply Bill")
				.parentId(null)
				.status(AppConstant.NEW_ENTITY)
				.build();

		//Create new bill category
		BillCategory bc = billCategoryService.saveNew(billCategory, getXCurrentAppUserDto("c@c.com", "1"));
		System.err.println("" + ((bc == null) ? "Bill Category Creation Failed" : "Bill Category Created"));
		Assert.assertNotNull("Bill Category Not Created", bc);

	}

	@Test
	public void testCreateBillCharge() {

		// The Biller BRANCA has the ID -- 06194C1D7C0F42E8821DE865FEFC169B
		Optional<Bill> bill = billService.findByID("06194C1D7C0F42E8821DE865FEFC169B");
		// The Bill Category has the ID -- F3579D72D6E74970B18BDE94F238CBF5
		Optional<Charge> charge = chargeService.findByID("F3579D72D6E74970B18BDE94F238CBF5");


		BillCharge billCharge = BillCharge.builder()
				.bill(bill.get())
				.charge(charge.get())
				.status(AppConstant.NEW_ENTITY)
				.build();

		// Create a Bill Set
		BillCharge b = billChargeService.saveNew(billCharge, getXCurrentAppUserDto("a@a.com", "1"));
		System.err.println("" + ((b == null) ? "Bill  Charge Creation Failed" : "Bill  Charge Created"));
		Assert.assertNotNull("Bill Charge Not Created", b);

	}

	@Test
	public void testCreateBillNotification() {

		// The Biller BRANCA has the ID -- 06194C1D7C0F42E8821DE865FEFC169B
		Optional<Bill> bill = billService.findByID("06194C1D7C0F42E8821DE865FEFC169B");
		// The Bill Category has the ID -- 4433DA8F6DB947A6BE6D55411C3C4R65
		Optional<NotificationType> notificationType = notificationTypeService.findByID("4433DA8F6DB947A6BE6D55411C3C4R65");


		BillNotification billNotification = BillNotification.builder()
				.bill(bill.get())
				.notificationType(notificationType.get())
				.status(AppConstant.NEW_ENTITY)
				.build();

		// Create a Bill Set
		BillNotification b = billNotificationService.saveNew(billNotification, getXCurrentAppUserDto("a@a.com", "1"));
		System.err.println("" + ((b == null) ? "Bill  Notification Creation Failed" : "Bill  Notification Created"));
		Assert.assertNotNull("Bill Notification Not Created", b);

	}

	@Test
	public void testCreateBillTransaction() {

		// The Biller BRANCA has the ID -- 06194C1D7C0F42E8821DE865FEFC169B
		Optional<Bill> bill = billService.findByID("5195F505A9E34B0CB9C0E1B135587467");
		// The Bill Category has the ID -- 5399CB301B4E476BB0768150A470F552
		Optional<PaymentStatus> paymentStatus = paymentStatusService.findByID("5399CB301B4E476BB0768150A470F552");


		BillTransaction bt = BillTransaction.builder()
				.bill(bill.get())
				.paymentStatus(paymentStatus.get())
				.appUser(getAppUser())
				.billReference("4er3ff")
				.issueDate(ZonedDateTime.now())
				.dueDate(ZonedDateTime.of(2016, 12, 31, 12, 0, 0, 0, ZoneId.systemDefault()))
				.expiredDate(ZonedDateTime.of(2016, 12, 31, 12, 0, 0, 0, ZoneId.systemDefault()))
				.status(AppConstant.NEW_ENTITY)
				.build();

		// Create a Bill Set
		BillTransaction b = billTransactionService.saveNew(bt, getXCurrentAppUserDto("a@a.com", "1"));
		System.err.println("" + ((b == null) ? "Bill  Transaction Creation Failed" : "Bill  Transaction Created"));
		Assert.assertNotNull("Bill Transaction Not Created", b);
	}
@Test
	public void testCreateMultipleBillsTransaction() {
		 String billIdArray[] ={"5195F505A9E34B0CB9C0E1B135587467","15CAC43AD39C4579B46FBDA619F6B664",
				 "5195F505A9E34B0CB9C0E1B135587467","15CAC43AD39C4579B46FBDA619F6B664"};
		List<BillTransaction> billTransactions = new ArrayList<>();

		// The Bill Category has the ID -- 5399CB301B4E476BB0768150A470F552
		Optional<PaymentStatus> paymentStatus = paymentStatusService.findByID("5399CB301B4E476BB0768150A470F552");

		for(String billerId:billIdArray){
			Optional<Bill> bill = billService.findByID(billerId);
			billTransactions.add(BillTransaction.builder()
							.bill(bill.get())
							.paymentStatus(paymentStatus.get())
							.appUser(getAppUser())
							.billReference(generateUniqueId())
							.issueDate(ZonedDateTime.now())
							.amountPayable(new BigDecimal(Math.random() * 10000))
							.dueDate(ZonedDateTime.of(2016, 12, 31, 12, 0, 0, 0, ZoneId.systemDefault()))
							.expiredDate(ZonedDateTime.of(2016, 12, 31, 12, 0, 0, 0, ZoneId.systemDefault()))
							.status(AppConstant.NEW_ENTITY)
							.build()
			);
		}


		// Create a Bill Set
		List<BillTransaction> b = billTransactionService.saveNew(billTransactions, getXCurrentAppUserDto("a@a.com", "1"));
		System.err.println("" + ((b == null) ? "Bill  Transaction Creation Failed" : "Bill  Transaction Created"));
		Assert.assertNotNull("Bill Transaction Not Created", b);
	}

	@Test
	public void testCreateCharge() {

		//1. Create a List of Charges
		List<Charge> chargeList = new ArrayList<>();

		// 2. Create an Array of Charge == Biller Id, hidden, amount-{"79CB7EAFEC3D4EC9876997B1F613B241", "true", "100.0"}
		String[][] chargeArr = {{"1DF1968B54E34DEF8F753CE656DFE9AF", "false", "100.0"}
				, {"1DF1968B54E34DEF8F753CE656DFE9AF", "false", "250.0"}};

		// 3. Iterate through, create the Bill Items, and add to a Set
		for (String[] cA : chargeArr)
			chargeList.add(Charge.builder()
					.checksum("checksum")
					.amount(new BigDecimal(Double.parseDouble(cA[2])))
					.hidden(Boolean.valueOf(cA[1]).booleanValue())
					.biller(billerService.findByID(cA[0]).get())
					.status(AppConstant.NEW_ENTITY)
					.build());

		// 4. Persist the bill Items
		List<Charge> chargeList1 = chargeService.saveNew(chargeList, getXCurrentAppUserDto("a@a.com", "1"));
		System.err.println("" + ((chargeList1 != null
				&& !chargeList1.isEmpty())
				? "Charge Created"
				: "Charge Failed Creation"));
		Assert.assertNotNull("Charge(s) Not Created", chargeList1);
	}

	@Test
	public void testCreateChargeViaService() {

		//1. Create a List of Charges
		List<ChargeDto> chargeList = new ArrayList<>();

		// 2. Create an Array of Charge == Biller Id, hidden, amount-{"79CB7EAFEC3D4EC9876997B1F613B241", "true", "100.0"}
		String[][] chargeArr = {{"1DF1968B54E34DEF8F753CE656DFE9AF", "false", "500.0", "JSS 2 End Of Year Party"}
				, {"1DF1968B54E34DEF8F753CE656DFE9AF", "false", "300.0", "JSS 2 School Badge"}};

		// 3. Iterate through, create the Bill Items, and add to a Set
		for (String[] cA : chargeArr)
			chargeList.add(ChargeDto.builder()
					.amount(new BigDecimal(Double.parseDouble(cA[2])))
					.hidden(Boolean.valueOf(cA[1]).booleanValue())
					.billerId(cA[0])
					.name(cA[3])
					.build());

		// 4. Call the Charge Service
		Optional<List<ChargeDto>> chargeDtoList
				= xBillerService.createCharge(chargeList, getXCurrentAppUserDto("a@a.com", "1"));

		System.err.println("" + ((chargeDtoList != null
				&& !chargeDtoList.isPresent())
				? "Charge Created"
				: "Charge Failed Creation"));
		Assert.assertNotNull("Charge(s) Not Created", chargeDtoList);
	}

	@Test
	public void testCreateBiller() {

		// Compose New Biller Object
		Biller biller = Biller.builder()
				.checksum("")
				.description("Technology Provider")
				.name("CWG Plc.")
				.appUser(getAppUser())
				.status(AppConstant.NEW_ENTITY)
				.build();

		//Create new biller
		Biller b = billerService.saveNew(biller, getXCurrentAppUserDto("a@a.com", "1"));
		System.err.println("" + ((b == null) ? "Biller Creation Failed" : "Biller Created"));
		Assert.assertNotNull("Biller Not Created", b);
	}

	@Test
//	@WithMockUser(username = "b@b.com", password = "1", roles = "BILLER") Ran Successfully
	@WithMockUser(username = "a@m.com", roles = "BILLER") // Ran Successfully
//	@WithUserDetails("b@b.com") Failed -- To be investigated later
	public void testCreateBillerViaService() {

		// Compose New Biller Object
		BillerConsumerUserAccountDto biller = BillerConsumerUserAccountDto.builder()
				.billerName("MIDA'S CIRCLE CLUB")
				.billerDescription("A Educational Service Provider")
				.email("ladineks247@gmail.com")
				.password("1")
				.fileName("Midas_circle_club")
				.fileType("png")
				.firstName("Chijioke")
				.lastName("Obinna")
				.middleName("")
				.addressLine1("20 Awolowo Road, Ikoyi, Lagos")
				.city("Ikoyi")
				.street("14 Kofo")
				.phoneNumber("08053266755")
				.lgaId("39B4FE54530C4A92825EDD521F0425B3")
				.stateId("8AD60D95DD024A8CA12ED28EA6487F6F")
				.build();

		Optional<Biller> b = xBillerService.createBiller(biller, getXCurrentAppUserDto("a@a.com", "1"));

		System.err.println("" + (!(b.isPresent()) ? "Biller Creation Failed" : "Biller Created"));
		Assert.assertNotNull("Biller Not Created", b);
	}

	@Test
//	@WithMockUser(username = "b@b.com", roles = "BILLER") // Ran Successfully
	public void testCreatePayment() {

		// Compose New PaymentDto Object
		PaymentDto paymentDto = PaymentDto.builder()
				.amountPaid(new BigDecimal(5000))
				.appFilePathId(null)
				.billTransactionId("1hrtru")
				.paymentReference("interswitch-09-21-3445")
				.paymentMethodId("04EB22783A8A4820925CB047F39ABA6E")
				.narration("Thank you Josiah for paying your bills!")
				.build();

		Optional<BillTransactionDto> b = xPaymentService.createPaymentRecordAndUpdateBillTransactionStatus(
				paymentDto, null,getXCurrentAppUserDto("b@b.com", "1")
		);

		System.err.println("" + (!(b.isPresent()) ? "Payment Failed" : "Payment Made"));
		Assert.assertNotNull("Payment Record could Not Created", b);
	}


	private AppUser getAppUser() {

		return appUserService
				.getRepository()
				.findOneByEmail("a@a.com")
				.get();

	}

	@Test
	public void findBillTransaction() {

		//1. retrieve the bill transaction
		BillTransaction billTransaction = billTransactionService.getRepository().findOne("19F0AA92F1374162991D9E9BDAB51B38");

		LOGGER.info("i did retrieve the id {}", billTransaction.getId());


	}

	@Test
	public void findBillTemplateByBiller() {

		//1. retrieve the bill transaction
		String biller = "1877B68F0BEA4C0BBFD12722CD3C75E6";

		Optional<List<Bill>> bill = billService.getRepository().findBillByBillerId(biller);

		LOGGER.info("i did retrieve the id {}", bill.get());

	}

	@Test
	public void findBillTemplateByBillerObject() {

		//1. retrieve the bill transaction
		Optional<Biller> biller = billerService.findByID("1877B68F0BEA4C0BBFD12722CD3C75E6");

		Optional<List<Bill>> bill = billService.getRepository().findBillByBillerId(biller.get());

		LOGGER.info("i did retrieve the id {}", bill.get());

	}

	@Test
	public void findNotificationTypes() {

		/*// Test the Notification List Query
		Optional<List<NotificationType>> listOptional = notificationTypeService.getRepository()
				.findAllSelectedNotificationType("'"+AppConstant.NotificationType.EMAIL + "','"
						+ AppConstant.NotificationType.SMS+"'");

		System.err.println(":::" + listOptional.isPresent() + ":::" + listOptional.get().size());

		for(NotificationType nt : listOptional.get())
			System.err.println("=="+nt);*/
		//LOGGER.info("i did retrieve the id {}", bill.get());

	}


	@Test
//	@Transactional
	public void findBillTransactionByBillId() {


		final BillTransaction transaction = billTransactionService.findByID("19F0AA92F1374162991D9E9BDAB51B38").get();
		LOGGER.info("transaction {}", transaction);
		LOGGER.info("transaction2 {}", transaction.getAppUser().getEmail());
		LOGGER.info("transaction2 {}", transaction.getBill().getName());
		final BillTransactionDto billTransactionDto = billTransactionService.entity2DTO(transaction);
		LOGGER.info("billTransactionDto {}", billTransactionDto);


		//Set<BillTransaction> billTransactions = transaction.getBill().getBillTransactions();

		//LOGGER.info("transaction3x {}", billTransactions.iterator().next().getId());

	}


	@Test
	public void createAppUser() {

		// Compose New Biller Object
		/*AppUserDetail appUserDetail = AppUser.builder()
				.checksum("")
				.gender("Technology Provider")
				.name("CWG Plc.")
				.appUser(getAppUser())
				.phonenumber("")
				.
				.status(AppConstant.NEW_ENTITY)
				.build();

		//Create new biller
		Biller b = billerService.saveNew(biller, getXCurrentAppUserDto("a@a.com", "1"));
		System.err.println("" + ((b == null) ? "Biller Creation Failed" : "Biller Created"));
		Assert.assertNotNull("Biller Not Created", b);*/
	}

	@Test
	public void testCreateBillTransactionViaService(){
		Optional<Bill> bill = billService.findByID("5195F505A9E34B0CB9C0E1B135587467");
		UploadedFileRowDto uploadedFileRowDto =  UploadedFileRowDto.builder().build();
		List<UploadedFileRowDto> uploadedFileRowDtos = new ArrayList<>();

		uploadedFileRowDtos.add(uploadedFileRowDto);

		UploadedBillTemplateDto uploadedBillTemplateDto =
				UploadedBillTemplateDto.builder()
				.bill(bill.get())
				.uploadedFileRowDtos(uploadedFileRowDtos)
				.build();

	//	xBillTransactionService.uploadBillTransactions(uploadedBillTemplateDto, null);

		Assert.assertNotNull("Found ", xBillTransactionService);
	}

	@Test
	public void testCreateAlertNotification() {
		// Send a Notification to the users here
		AlertNotification notification = AlertNotification.builder()
				.token(ID.generateUUIDString())
				.checksum("checksum")
				.purpose(AppConstant.UserAccountNotificationType.FIRST_TIME_LOGIN.name())
				.valueHolder(getAppUser().getId())
				.status(AppConstant.NEW_ENTITY)
				.build();
		alertNotificationService.saveNew(notification, null);

	}

}
