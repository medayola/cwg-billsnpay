package com.cwg.billsnpay.service.main.impl;

import com.cwg.billsnpay.domain.*;
import com.cwg.billsnpay.domain.Currency;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.domain.BillDto;
import com.cwg.billsnpay.dto.domain.BillItemDto;
import com.cwg.billsnpay.dto.domain.ChargeDto;
import com.cwg.billsnpay.dto.service.CustomBillDto;
import com.cwg.billsnpay.dto.service.CustomDonationBillDto;
import com.cwg.billsnpay.dto.service.CustomSentBillReport;
import com.cwg.billsnpay.exception.ModelAlreadyExistException;
import com.cwg.billsnpay.exception.ModelNotFoundException;
import com.cwg.billsnpay.security.domain.XCurrentAppUserDto;
import com.cwg.billsnpay.service.gen.*;
import com.cwg.billsnpay.service.main.XBillService;
import com.cwg.billsnpay.service.main.XPaymentService;
import com.cwg.billsnpay.service.main.XTemplateService;
import com.cwg.billsnpay.service.main.XUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 17, 2016  10:23 AM
 * -------------------------------------------------------------
 */
@Service
@Transactional
public class XBillServiceImpl implements XBillService {

	private static final Logger LOGGER = LoggerFactory.getLogger(XBillServiceImpl.class);

	//@formatter:off
	@Inject private BillService billService;
	@Inject private BillTransactionService billTransactionService;
	@Inject private BillCategoryService billCategoryService;
	@Inject private BillerService billerService;
	@Inject private BillItemService billItemService;
	@Inject private BillTypeService billTypeService;
	@Inject private ChargeService chargeService;
	@Inject private BillChargeService billChargeService;
	@Inject private ProcessingFeeBurdenBearerTypeService processingFeeBurdenBearerTypeService;
	@Inject private BillBreakDownPreferenceService billBreakDownPreferenceService;
	@Inject private BillBreakDownPreferenceTypeService billBreakDownPreferenceTypeService;
	@Inject private NotificationTypeService notificationTypeService;
	@Inject private BillNotificationService billNotificationService;
	//@Inject private XBillTransactionService xBillTransactionService;
	@Inject private XBillService xBillService;
	@Inject private CurrencyService currencyService;
	@Inject private XPaymentService xPaymentService;
	@Inject private XTemplateService xTemplateService;
	@Inject private TemplateService templateService;
	@Inject private SysRevenueTypeService sysRevenueTypeService;
	@Inject private CustomBillCommissionSetupService customBillCommissionSetupService;
	@Inject private CustomBillConvenienceFeeService customBillConvenienceFeeService;
	@Inject private XUserService xUserService;
	@Inject private BillDiscountSettingService billDiscountSettingService;

	//@formatter:on

	@Override
	public Collection<BillTransaction> findBillTransactionsForUser(String userId) {

		final Collection<BillTransaction> billsForUser
				= billTransactionService.getRepository().findBillTransactionsForUser(userId);
		return billsForUser;
	}

	@Override
	public Optional<Bill> updateBillTemplate(String templateId, String billId, XCurrentAppUserDto xCurrentAppUserDto) throws Exception {

		LOGGER.debug("about to update bill template for bill {} with template id {} ", billId, templateId);

		Bill foundBill = billService.findByID(billId).orElseThrow(() ->
				new ModelNotFoundException("invalid bill id "));

		Template template = templateService.findByID(templateId).orElseThrow(() ->
				new ModelNotFoundException("invalid template id"));


		if(AppConstant.TEMPLATE_TYPE.PAYMENT_RECEIPT.equals(template.getTemplateType().getId())){

			foundBill.setReceiptTemplate(template);

		}else if(AppConstant.TEMPLATE_TYPE.INVOICE.equals(template.getTemplateType().getId())){

			foundBill.setInvoiceTemplate(template);
		}
		else return Optional.of(foundBill);

		LOGGER.debug("about to update bill with the new template");
		foundBill = billService.saveUpdate(foundBill, xCurrentAppUserDto);

		LOGGER.debug("finished updating the bill with the new template");

		return Optional.of(foundBill);
	}

	@Override
	public Optional<List<BillTransaction>> findUnpaidBillTransactionByBillReferenceOrMemberId(String billReference) {

		LOGGER.debug("about to find payment status of all unpaid");

		Optional<List<BillTransaction>> found = billTransactionService.getRepository()
				.searchForTransactionByReferenceId(billReference,
						AppConstant.PaymentStatus.NOT_PAID);

		if (found.isPresent()) {
			LOGGER.debug("transactions that i found are this size{} ", found.get().size());
		}

		return found;
	}


	/**
	 *
	 * @param billId
	 * @param receiptTemplateId
	 * @param invoiceTemplateId
	 * @param xCurrentAppUserDto
	 * @return
	 */
	@Override
	public Optional<Bill> updateBillNotificationTemplates(String billId,
														  String receiptTemplateId,
														  String invoiceTemplateId,
														  XCurrentAppUserDto xCurrentAppUserDto) {

		LOGGER.debug("about to update bill notification templates for bill with id {} ", billId);

		Bill bill = billService.findByID(billId).orElseThrow(()->new ModelNotFoundException("Invalid bill id"));
		Template receiptTemplate = null, invoiceTemplate = null;

		if(!StringUtils.isEmpty(receiptTemplateId))
			receiptTemplate = templateService.findByID(receiptTemplateId).orElseThrow(()->
					new ModelNotFoundException("invalid receipt template"));

		if(!StringUtils.isEmpty(invoiceTemplateId))
			invoiceTemplate = templateService.findByID(invoiceTemplateId).orElseThrow(()->
					new ModelNotFoundException("invalid invoice template"));

		LOGGER.debug("finished validating template ids, will begin updating the bill object");

		bill.setInvoiceTemplate(invoiceTemplate);
		bill.setReceiptTemplate(receiptTemplate);

		try{

			LOGGER.debug("about updating the bill service ");
			bill = billService.saveUpdate(bill, xCurrentAppUserDto);
			LOGGER.debug("finished updating the bill service ");

		}catch (Exception e){
			LOGGER.error(e.getMessage());
			return Optional.empty();
		}

		return Optional.of(bill);
	}

	@Override
	public BillDto updateBillRevenueStrategy(String billId, String sysRevenueTypeId, BigDecimal revenueAmount,
											 BigDecimal discountAmount,
											 XCurrentAppUserDto xCurrentAppUserDto) throws Exception {

		LOGGER.debug("about to update bill revenue to the new strategy");
		SysRevenueType sysRevenueType =
				sysRevenueTypeService.findByID(sysRevenueTypeId).orElseThrow(() ->
						new ModelNotFoundException("Invalid system revenue type"));

		Bill bill = billService.findByID(billId).orElseThrow(() ->
				new Exception("Invalid bill template"));

		Currency naira = currencyService.findByID(AppConstant.Currency.NAIRA).orElseThrow(() ->
				new ModelNotFoundException("Invalid currency set up"));

		AppUserDetail currentUser = xUserService.findByUserId(xCurrentAppUserDto.getCurrentUserId()).orElseThrow(() ->
		new ModelNotFoundException("invalid user"));

		//check if a custom convenience fee had been set before, set to deactivated if so
		if(AppConstant.SysRevenueType.REVENUE_TYPE_CONVENIENCE_FEE.equals(bill.getSysRevenueType().getId())){

			List<CustomBillConvenienceFee> customBillConvenienceFees = customBillConvenienceFeeService.getRepository()
					.findByCurrencyAndBillAndActive(naira, bill, true);

			if(customBillConvenienceFees.size() > 0){

				for(CustomBillConvenienceFee customBillConvenienceFee : customBillConvenienceFees){

					LOGGER.debug("setting the current convenience fee set up to not activated");
					customBillConvenienceFee.setActive(false);
					customBillConvenienceFee.setDeactivatedBy(currentUser.getAppUser());
					customBillConvenienceFee.setDateDeactivated(ZonedDateTime.now());
					customBillConvenienceFeeService.saveUpdate(customBillConvenienceFee, xCurrentAppUserDto);
				}

			}
		}else if(AppConstant.SysRevenueType.REVENUE_TYPE_COMMISSION.equals(bill.getSysRevenueType().getId())){

			List<CustomBillCommissionSetup> customBillCommissionSetups =
					customBillCommissionSetupService.getRepository().findByBillAndCurrencyAndActive(bill, naira, true);

			if(customBillCommissionSetups.size() > 0){

				for(CustomBillCommissionSetup customBillCommissionSetup : customBillCommissionSetups){

					LOGGER.debug("setting the current  commission setup to not activated ");
					customBillCommissionSetup.setActive(false);
					customBillCommissionSetup.setDeactivatedBy(currentUser.getAppUser());
					customBillCommissionSetup.setDateDeactivated(ZonedDateTime.now());
					customBillCommissionSetupService.saveUpdate(customBillCommissionSetup, xCurrentAppUserDto);
				}
			}
		}

		//after updating all the current values, now update the current bill with the new strategy
		bill.setSysRevenueType(sysRevenueType);
		//if type commission create a custom commission record
		if(AppConstant.SysRevenueType.REVENUE_TYPE_COMMISSION.equals(sysRevenueTypeId)){

			LOGGER.debug("about to save new commission set up for bill {} ", bill.getId());

			customBillCommissionSetupService.saveNew(CustomBillCommissionSetup.builder()
							.activatedBy(currentUser.getAppUser())
							.status(AppConstant.NEW_ENTITY)
							.active(true)
					.bill(bill)
					.commissionPercentage(revenueAmount)
					.dateActivated(ZonedDateTime.now())
					.currency(naira)
					.activatedBy(currentUser.getAppUser())
					.maxRevenueCap(new BigDecimal(0))
							.build(),
					xCurrentAppUserDto);

			LOGGER.debug("finished saving new custom commission set up for bill {} ", bill.getId());

		}else if(AppConstant.SysRevenueType.REVENUE_TYPE_CONVENIENCE_FEE.equals(sysRevenueTypeId)){

			LOGGER.debug("about to save a new convenience fee setup for bill {} ", bill.getId());

			customBillConvenienceFeeService.saveNew( CustomBillConvenienceFee.builder()
					.activatedBy(currentUser.getAppUser())
					.status(AppConstant.NEW_ENTITY)
					.active(true)
					.bill(bill)
					.convenienceAmount(revenueAmount)
					.dateActivated(ZonedDateTime.now())
					.currency(naira)
					.activatedBy(currentUser.getAppUser())
					.build(), xCurrentAppUserDto);

			LOGGER.debug("successfully saved custom convenience fee set up");
		}
		//if

		LOGGER.debug("update bill record with new strategy");
		billService.saveNew(bill, xCurrentAppUserDto);

		BillDiscountSetting billDiscountSetting;


		List<BillDiscountSetting> billDiscountSettingList =
				billDiscountSettingService.getRepository().findActiveDiscountByBill(bill, true);

		LOGGER.debug("update all the existing discounts to inactive");
		if(billDiscountSettingList.size() > 0){

			for(BillDiscountSetting b : billDiscountSettingList){
				b.setActive(false);
				billDiscountSettingService.saveUpdate(b, xCurrentAppUserDto);

			}

		}

			billDiscountSetting = BillDiscountSetting.builder()
					.active(true)
					.bill(bill)
					.setUpBy(currentUser.getAppUser())
					.status(AppConstant.NEW_ENTITY)
					.discountPercentage(discountAmount)
					.build();

			LOGGER.debug("saving the new bill discount settings");
			billDiscountSettingService.saveNew(billDiscountSetting, xCurrentAppUserDto);





		LOGGER.debug("finished updating bill record");
		return billService.entity2DTO(bill);
	}

	@Override
	public List<CustomDonationBillDto> findCreatedDonations(@NotNull Biller biller) {

		LOGGER.debug("about to find all donations created by the biller {} ", biller.getId());

		if(!biller.getBillerType().getId().equals(AppConstant.BillerType.NGO)){

			return new ArrayList<>();
		}

		List<CustomDonationBillDto> customDonationBillDtos = new ArrayList<>();

		Optional<List<Bill>> bills =  billService.getRepository().findBillByBillerId(biller);


		if(bills.isPresent()){

			customDonationBillDtos = bills2DonationDtos(bills.get());
		}

		return customDonationBillDtos;
	}


	@Override
	public List<CustomDonationBillDto> bills2DonationDtos(List<Bill> bills){
		return bills.stream().map(this::bill2DonationDto).collect(Collectors.toList());
	}

	@Override
	public CustomDonationBillDto bill2DonationDto(Bill bill){

		LOGGER.debug("about to convert bill to customDonationBillDto");
		DecimalFormat df = new DecimalFormat("#,##0.00");
		DateTimeFormatter format = DateTimeFormatter.ofPattern("mm-d-yyyy");

		List<BillTransaction> transactions = billTransactionService.getRepository().
				findAllBillTransactionByStatusAndBill(bill.getId(),
						AppConstant.PaymentStatus.PAID);

		BigDecimal totalAmountPaid = new BigDecimal(0);

		for(BillTransaction transaction : transactions){

			//make sure all the amount is not in naira, then convert
			if(transaction.getTransactionCurrency().getId().equals(AppConstant.Currency.NAIRA)){

				//currency is in naira, go ahead and add
				totalAmountPaid = totalAmountPaid
						.add(transaction.getAmountPayable());
			}else{

				//currency is not in naira, please performa conversion
				try{

					totalAmountPaid = totalAmountPaid.add(xPaymentService
							.convertAmountToNaira(transaction.getAmountPayable(), transaction.getTransactionCurrency()));

				}catch (Exception e){

					LOGGER.error("unable to convert to naira");
					//handle later, the currency was not found to convert
					//should not really happen now until system become dynamic

				}

			}



		}


		return CustomDonationBillDto.builder()
				.billId(bill.getId())
				.currencyid((bill.getCurrency() != null) ? bill.getCurrency().getId() : null)
				.currencySymbol((bill.getCurrency() != null) ? bill.getCurrency().getSymbol() : null)
				.createdOn(format.format(bill.getCreatedDate()))
				.description(bill.getDescription())
				.url(bill.getWebsite())
				.amountCollectedSoFar(totalAmountPaid)
				.name(bill.getName())
				.formattedTotalAmountCollected(df.format(totalAmountPaid))
				.totalNumberOfDonations(transactions.size())
				.build();
	}

	@Override
	public CustomSentBillReport getSentBillReport(Bill bill){


		return null;
	}

	@Override
	public Optional<Bill> createBill(CustomBillDto customBillDto, XCurrentAppUserDto xCurrentAppUserDto) {

		LOGGER.debug("//0. find the processingFeeBurdenBearerType object from the supplied processingFeeBurde");
		//0. find the processingFeeBurdenBearerType object from the supplied processingFeeBurdenBearerTypeId
		final Optional<ProcessingFeeBurdenBearerType> feeBurdenBearerType =
				processingFeeBurdenBearerTypeService
						.findByID(customBillDto.getBillDto().getProcessingFeeBurdenBearerTypeId());

		// 1. Get the Bill's Category and Biller Details
		LOGGER.debug("1. Get the Bill's Category and Biller Details");

		Optional<Biller> biller = billerService.findByID(customBillDto.getBillDto().getBillerId());
		Optional<BillCategory> billCategory = billCategoryService.findByID(customBillDto.getBillDto().getBillCategoryId());

		LOGGER.debug("step 2 {}", billCategory);
		// 2. Get the Charges setup for the bill by the Biller as well as the default convience charge
		List<ChargeDto> chargeList = ((List<ChargeDto>) customBillDto.getChargeDto());

		LOGGER.debug("step 3, {}", chargeList);
		// 3. Get the BillType selected for this bill
		Optional<BillType> billType = billTypeService.findByID(customBillDto.getBillDto().getBillTypeId());

		LOGGER.debug("step 4 {} ", billType);
		// 4. Get the BillBreakDownType if Selected (This created as a General BillBreakDownType)
		Optional<BillBreakDownPreferenceType> billBreakDownPreferenceType =
				(customBillDto.getBillDto().isAllowPartialPayment())
						? billBreakDownPreferenceTypeService.findByID(AppConstant.BillBreakDownPreferenceType.PERCENTAGE)
						: billBreakDownPreferenceTypeService.findByID("");

		LOGGER.debug("step 5 {} ", billBreakDownPreferenceType);

		// 5. Get The Default Notification Type any other if chosen
		List<Optional<NotificationType>> notOptionalList = new ArrayList<>();
		// Get the default Notification Type - Email
		notOptionalList.add(notificationTypeService.findByID(AppConstant.NotificationType.EMAIL));
		// Check if the sms is enable
		Optional<NotificationType> notificationType = (customBillDto.isSmsNotificationEnabled())
				? notificationTypeService.findByID(AppConstant.NotificationType.SMS)
				: notificationTypeService.findByID("");

		if (notificationType.isPresent())
			notOptionalList.add(notificationType);

		LOGGER.debug("step 6 ");

		//added step find the bill currency, to enable multi currency billing

		Optional<Currency> currency = (customBillDto.getBillDto().getCurrencyId() != null)?
				currencyService.findByID(customBillDto.getBillDto().getCurrencyId()) :
				currencyService.findByID(AppConstant.Currency.NAIRA);


		// 6. Create Bill details from the supplied BillDto
		// Set the Id to empty String


		//get all the default templates

		 Optional<Template> paymentReceiptTemplate =
				 xTemplateService.getSystemTemplate(AppConstant.TEMPLATE_TYPE.PAYMENT_RECEIPT);

		Optional<Template> dueEmailReminderTemplate =
				xTemplateService.getSystemTemplate(AppConstant.TEMPLATE_TYPE.DUE_REMINDER_EMAIL_ALERT);

		Optional<Template> dueSmsReminderTemplate =
				xTemplateService.getSystemTemplate(AppConstant.TEMPLATE_TYPE.DUE_SMS_REMINDER_ALERT);


		Optional<Template> newBillEmailAlertTemplate =
				xTemplateService.getSystemTemplate(AppConstant.TEMPLATE_TYPE.NEW_BILL_EMAIL_ALERT);

		Optional<Template> newBillSmsTemplate =
				xTemplateService.getSystemTemplate(AppConstant.TEMPLATE_TYPE.NEW_BILL_SMS_ALERT);

		Optional<Template> reminderEmailTemplate =
				xTemplateService.getSystemTemplate(AppConstant.TEMPLATE_TYPE.REMINDER_EMAIL_ALERT);

		Optional<Template> reminderSmsTemplate =
				xTemplateService.getSystemTemplate(AppConstant.TEMPLATE_TYPE.REMINDER_SMS_ALERT);

		//get the default billsnpay revenue strategy which is convenience fee and set
		SysRevenueType convenienceFeeSetup = sysRevenueTypeService
				.findByID(AppConstant.SysRevenueType.REVENUE_TYPE_CONVENIENCE_FEE)
				.orElse(null);


		Bill bill = Bill.builder()
				.biller(biller.get())
				.receiptTemplate((paymentReceiptTemplate.isPresent())? paymentReceiptTemplate.get() : null)
				.dueEmailReminderTemplate((dueEmailReminderTemplate.isPresent())? dueEmailReminderTemplate.get() : null)
				.dueSmsReminderTemplate((dueSmsReminderTemplate.isPresent())? dueSmsReminderTemplate.get() : null)
				.newBillEmailTemplate((newBillEmailAlertTemplate.isPresent())? newBillEmailAlertTemplate.get() : null)
				.newBillSmsTemplate((newBillSmsTemplate.isPresent())? newBillSmsTemplate.get() : null)
				.emailReminderTemplate((reminderEmailTemplate.isPresent())? reminderEmailTemplate.get() : null)
				.smsReminderTemplate((reminderSmsTemplate.isPresent())? reminderSmsTemplate.get() : null)
				.hiddenBillFlag(customBillDto.isServiceBill())
				.currency((currency.isPresent())? currency.get(): null)
				.name(customBillDto.getBillDto().getName())
				.description(customBillDto.getBillDto().getDescription())
				.billCategory(billCategory.get())
				.billNotificationFrequency(customBillDto.getBillDto().getBillNotificationFrequency())
				.recurrentFlag(customBillDto.getBillDto().isRecurrentFlag())
				.processingFeeBurdenBearerType(feeBurdenBearerType.get())
				.billType(billType.get())
				.website(customBillDto.getBillDto().getUrl())
				.allowPartialPayment(customBillDto.getBillDto().isAllowPartialPayment())
				.notificationOffSet(customBillDto.getNotificationOffset())
				.status(AppConstant.NEW_ENTITY)
				//set the revenue stream by default as convenience setup
				.sysRevenueType(convenienceFeeSetup)
				.build();



		LOGGER.debug("bill to create  ", bill);

		// Attach the bill to a Biller, Category and set the status of the Bill
		bill.setBiller(biller.get());
		bill.setBillCategory(billCategory.get());
		bill.setBillType(billType.get());

		LOGGER.debug("attaching bill to a biller {} ", bill);


		// Save the Bill Details
		Bill b = billService.saveNew(bill, xCurrentAppUserDto);

		LOGGER.debug("finished saving the bill{}  ", b);
		// 7. Create the BillItems for the Bill
		List<BillItemDto> billItems = (List<BillItemDto>) customBillDto.getBillItemDto();
		List<BillItem> billItemList = new ArrayList<>();

		// Attach the bill to each BillItem
		billItems.forEach(billItem -> {
			billItemList.add(BillItem.builder()
					.bill(b)
					.amount(billItem.getAmount())
					.name(billItem.getName())
					.uuid(UUID.randomUUID().toString())
					.status(AppConstant.NEW_ENTITY)
					.build()
			);
		});
		// Save the bill Items
		List<BillItem> savedItems = billItemService.saveNew(billItemList, xCurrentAppUserDto);

		LOGGER.debug("finished saving items {} ", savedItems);

		// 8. Map the Charges for the Bill and store the Bill Charges Entity
		List<BillCharge> billChargeList = new ArrayList<>();
		if (chargeList == null) chargeList = new ArrayList<>();
		chargeList.forEach(charge -> {
			billChargeList.add(BillCharge.builder()
					.bill(b)
					.charge(chargeService.dto2Entity(charge))
					.status(AppConstant.NEW_ENTITY)
					.build());
		});

		LOGGER.debug("about saving charges {} ", billChargeList);
		// 9. Save the bill charge(s)
		List<BillCharge> savedCharges = billChargeService.saveNew(billChargeList, xCurrentAppUserDto);


		LOGGER.debug("saved charges {} ", savedCharges);
		// 10. BillBreakDownPreference
		if (billBreakDownPreferenceType.isPresent()) {
			//10.1 Build a JSON of the breakdown
			LOGGER.debug("int he bill breakdown preference charge ");
			int counter = 0;
			Map<String, Object> partPaymentInPercentage = new HashMap<>();
			partPaymentInPercentage.put("installment" + (++counter),
					customBillDto.getMinimumPercentageForFirstInstallment());
			partPaymentInPercentage.put("installment" + (++counter),
					(100.0 - customBillDto.getMinimumPercentageForFirstInstallment()));

			LOGGER.debug("about building the breakdown preference ");
			// 10.2 Build/Construct the BillBreakDownPreference
			BillBreakDownPreference billBreakDownPreference = BillBreakDownPreference.builder()
					.billBreakDownPreferenceType(billBreakDownPreferenceType.get())
					.bill(b)
					.billBreakDownPreferenceValue(toJson(partPaymentInPercentage))
					.status(AppConstant.NEW_ENTITY)
					.build();

			// 10.3 Save the BillBreakDownPreference
			billBreakDownPreferenceService.saveNew(billBreakDownPreference, xCurrentAppUserDto);
			LOGGER.debug("break down preference built");
		}

		LOGGER.debug("saving the proper bill notification");
		// 11. BillNotitification
		if (!notOptionalList.isEmpty()) {
			// 11.1 Build/Construct a List of BillNotification
			List<BillNotification> billNotificationList = new ArrayList<>();
			notOptionalList.stream().forEach(bnList -> {
				billNotificationList.add(
						BillNotification.builder()
								.bill(b)
								.notificationType(bnList.get())
								.status(AppConstant.NEW_ENTITY)
								.build()
				);
			});

			// 11.2 Save the BillNotification Mapping
			billNotificationService.saveNew(billNotificationList, xCurrentAppUserDto);
		}

		return Optional.of(b);
	}

	/**
	 * Creates the bill from an aggregation of the bill components
	 *
	 * @param customBillDto
	 * @param xCurrentAppUserDto
	 * @return
	 */
	@Override
	public Optional<Bill> updateBillTemplate(CustomBillDto customBillDto, XCurrentAppUserDto xCurrentAppUserDto) {
		//0. find the processingFeeBurdenBearerType object from the supplied processingFeeBurdenBearerTypeId
		final Optional<ProcessingFeeBurdenBearerType> feeBurdenBearerType =
				processingFeeBurdenBearerTypeService
						.findByID(customBillDto.getBillDto().getProcessingFeeBurdenBearerTypeId());

		// 1. Get the Bill's Category and Biller Details
		Optional<Biller> biller = billerService.findByID(customBillDto.getBillDto().getBillerId());
		Optional<BillCategory> billCategory = billCategoryService.findByID(customBillDto.getBillDto().getBillCategoryId());

		// 2. Get the Charges setup for the bill by the Biller as well as the default convience charge
		List<ChargeDto> chargeList = ((List<ChargeDto>) customBillDto.getChargeDto());

		// 3. Get the BillType selected for this bill
		Optional<BillType> billType = billTypeService.findByID(customBillDto.getBillDto().getBillTypeId());

		// 4. Get the BillBreakDownType if Selected (This created as a General BillBreakDownType)
		Optional<BillBreakDownPreferenceType> billBreakDownPreferenceType =
				(customBillDto.getBillDto().isAllowPartialPayment())
						? billBreakDownPreferenceTypeService.findByID(AppConstant.BillBreakDownPreferenceType.PERCENTAGE)
						: billBreakDownPreferenceTypeService.findByID("");

		// 5. Get The Default Notification Type any other if chosen
		List<NotificationType> notOptionalList = new ArrayList<>();
		// Get the default Notification Type - Email
		notOptionalList.add(notificationTypeService.findByID(AppConstant.NotificationType.EMAIL).get());
		// Check if the sms is enable
		Optional<NotificationType> notificationType = (customBillDto.isSmsNotificationEnabled())
				? notificationTypeService.findByID(AppConstant.NotificationType.SMS)
				: notificationTypeService.findByID("");

		if (notificationType.isPresent())
			notOptionalList.add(notificationType.get());

		// 6. Create Bill details from the supplied BillDto
		// Set the Id to empty String
		Optional<Bill> optionalBill = billService.findByID(customBillDto.getBillDto().getId());
		Bill bill = optionalBill.get();
		bill.setBiller(biller.get());
		bill.setName(customBillDto.getBillDto().getName());
		bill.setDescription(customBillDto.getBillDto().getDescription());
		bill.setBillCategory(billCategory.get());
		bill.setBillNotificationFrequency(customBillDto.getBillDto().getBillNotificationFrequency());
		bill.setRecurrentFlag(customBillDto.getBillDto().isRecurrentFlag());
		bill.setProcessingFeeBurdenBearerType(feeBurdenBearerType.get());
		bill.setBillType(billType.get());
		bill.setAllowPartialPayment(customBillDto.getBillDto().isAllowPartialPayment());
		bill.setNotificationOffSet(customBillDto.getNotificationOffset());

		// Update the Bill Template Details
		Bill b = null;
		try {
			b = billService.saveUpdate(bill, xCurrentAppUserDto);
		} catch (Exception ex) {
			LOGGER.debug("BillTemplate Details Upload Failed {}", ex.getLocalizedMessage());
		}
		// 7. Create the BillItems for the Bill
		List<BillItemDto> billItems = (List<BillItemDto>) customBillDto.getBillItemDto();
		List<BillItem> billItemList = new ArrayList<>();

		// Attach the bill to each BillItem
		for (BillItemDto billItem : billItems) {
			billItemList.add(billItemService.dto2Entity(billItem));
		}
		// Update the bill Items detailss
		try {
			billItemService.saveUpdate(billItemList, xCurrentAppUserDto);
		} catch (Exception e) {
			e.printStackTrace();
		}

		// 8. Map the Charges for the Bill and store the Bill Charges Entity
		// 8.1 Retrieve the existing BillCharge
		Optional<List<BillCharge>> billChargeListOptional = billChargeService
				.getRepository()
				.findBillChargeByBillTemplate(b);
		// 8.2 Check if it exist, the delete
		if (billChargeListOptional.isPresent())
			billChargeService.delete(billChargeListOptional.get());

		// 8.3 Rebuild the billChargeList content
		List<BillCharge> billChargeList = new ArrayList<>();
		for (ChargeDto charge : chargeList) {
			billChargeList.add(BillCharge.builder()
					.bill(b)
					.charge(chargeService.dto2Entity(charge))
					.status(AppConstant.NEW_ENTITY)
					.build());
		}

		// 9. Save the bill charge(s) if available
		if (!billChargeList.isEmpty()) {
			try {
				billChargeService.saveUpdate(billChargeList, xCurrentAppUserDto);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		// 10. BillBreakDownPreference
		if (billBreakDownPreferenceType.isPresent()) {
			//10.1 Build a JSON of the breakdown
			int counter = 0;
			Map<String, Object> partPaymentInPercentage = new HashMap<>();
			/*partPaymentInPercentage.put("installment"+(++counter),
					customBillDto.getMinimumPercentageForFirstInstallment());
			partPaymentInPercentage.put("installment"+(++counter),
					(100.0 - customBillDto.getMinimumPercentageForFirstInstallment()));*/

			// 10.2 Fetch the BillBreakDownPreference
			Optional<BillBreakDownPreference> billBreakDownPreference = billBreakDownPreferenceService.
					getRepository().findBillBreakDownPreferenceyBillTemplate(b);

			if (billBreakDownPreference.isPresent()) {
				billBreakDownPreference.get().setBillBreakDownPreferenceType(billBreakDownPreferenceType.get());
				billBreakDownPreference.get().setBillBreakDownPreferenceValue(toJson(partPaymentInPercentage));

				// 10.3 Save the BillBreakDownPreference
				try {
					billBreakDownPreferenceService.saveUpdate(billBreakDownPreference.get(), xCurrentAppUserDto);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		}

		// 11. Bill Notitification
		if (!notOptionalList.isEmpty()) {
			// 11.1 Fetch List from the DB
			Optional<List<BillNotification>> billNotificationListOptional = billNotificationService
					.getRepository().findBillNotificationByBillTemplate(b);

			if (billNotificationListOptional.isPresent()) {
				BillNotification billNotification = null;
				if (billNotificationListOptional.get().size() > notOptionalList.size()) {


					for (BillNotification billNotification1 : billNotificationListOptional.get()) {
						// Find the SMS BillNotification
						if (billNotification1.getNotificationType()
								.getId().equals(AppConstant.NotificationType.SMS)) {
							billNotification = billNotification1;
						}
					}
					// Delete the SMS BillNotification
					billNotificationService.delete(billNotification);
				} else if (billNotificationListOptional.get().size() < notOptionalList.size()) {
					billNotification = BillNotification.builder()
							.bill(b)
							.notificationType(notOptionalList.get(1))
							.status(AppConstant.NEW_ENTITY)
							.build();

					//Save the new selected SMS notification
					billNotificationService.saveNew(billNotification, xCurrentAppUserDto);
				}
			}
		}

		return Optional.of(b);
	}

	@Override
	public Object[] findBillItemNamesForBill(String billId) {
		return billItemService.getRepository().findBillItemNamesForBill(billId);
	}

	@Override
	public Optional<List<BillItem>> findBillItemByBill(Bill bill) {
		return billItemService.getRepository().findByBill(bill);
	}

	@Override
	public Optional<Bill> findBillWithBillTypeRef(String id) {
		return billService.getRepository().findBillByBillTypeRef(id);
	}

	private String toJson(final Map<String, Object> data) {
		StringBuilder jsonStringValue = new StringBuilder("{\n");
		// Declare a prefix
		String prefix = "";
		// Build the Json String
		for (String key : data.keySet()) {
			jsonStringValue
					.append(prefix)
					.append("\"")
					.append(key)
					.append("\"")
					.append(":")
					.append(data.get(key));
			prefix = ",";
		}
		// Return the built Json String
		return jsonStringValue.toString();
	}

	@Override
	public Bill createDonation(String donationName, String description,String url, String billerId, XCurrentAppUserDto xCurrentAppUserDto) throws ModelAlreadyExistException, ModelNotFoundException {

		LOGGER.debug("about to create donation {} ", donationName);

		Optional<Biller> foundBiller =  billerService.findByID(billerId);

		if(foundBiller.isPresent()){
			LOGGER.debug("Check to see if donation name already exists");
			Optional<Bill> foundDonation = billService.getRepository().findBillByBillName(donationName,
					foundBiller.get().getId());

			if(foundDonation.isPresent()){
				throw new ModelAlreadyExistException("Donation already exist");
			}

			List<BillItemDto> items = new ArrayList<>();
			items.add(BillItemDto.builder()
					.amount(new BigDecimal(0))
					.name(AppConstant.AMOUNT)
					.description("amount")
					.build());

			Optional<Bill> bill = xBillService.createBill(CustomBillDto.builder()
					.billDto(BillDto
							.builder()
							.billerId(foundBiller.get().getId())
							.description(description)
							.allowPartialPayment(false)
							.url(url)
							//hardcoded naira as the currency for now
							.currencyId(AppConstant.Currency.NAIRA)
							//notifies them every 30 days
							.billNotificationFrequency(30)
							.notificationOffSet(3)
							.billCategoryId(AppConstant.BillCategory.OTHERS)
							.billTypeId(AppConstant.BillType.DYNAMIC)
							.name(donationName)
							.recurrentFlag(false)
							.processingFeeBurdenBearerTypeId(AppConstant.ProcessingFeeBurdenBearerType.BILLER)
							.build())
					.billItemDto(items)
					.minimumPercentageForFirstInstallment(0)
					.smsNotificationEnabled(true)
					.notificationOffset(3)
					.chargeDto(new ArrayList<>())
					.build(), xCurrentAppUserDto);

			LOGGER.debug("finished creating bill");


			if(bill.isPresent()) return bill.get();

		}else throw new ModelNotFoundException("Biller not found");


		return null;
	}
}
