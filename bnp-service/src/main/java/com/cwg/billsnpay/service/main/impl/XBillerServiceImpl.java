package com.cwg.billsnpay.service.main.impl;

import com.cwg.billsnpay.domain.*;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.domain.xtras.ID;
import com.cwg.billsnpay.dto.api.ApiRegisteredNgo;
import com.cwg.billsnpay.dto.domain.ChargeDto;
import com.cwg.billsnpay.dto.service.BillerConsumerUserAccountDto;
import com.cwg.billsnpay.dto.service.SelfRegistrationDto;
import com.cwg.billsnpay.exception.ModelAlreadyExistException;
import com.cwg.billsnpay.security.domain.XCurrentAppUserDto;
import com.cwg.billsnpay.service.gen.*;
import com.cwg.billsnpay.service.main.XBillerService;
import com.cwg.billsnpay.service.main.XNotificationService;
import com.cwg.billsnpay.service.main.XUserService;
import lombok.Getter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 16, 2016  7:56 PM
 * -------------------------------------------------------------
 */
@Service
@Transactional
//@PreAuthorize("hasRole('ROLE_BILLER')")
//@PreAuthorize("hasAuthority('" + RoleConstants.LIST_GROUP + "')")

//@PreAuthorize("hasRole('" + AppConstant.RoleConstant.ROLE_BILLER + "')")
public class XBillerServiceImpl implements XBillerService {

	//@formatter:off
	@Inject @Getter private BillService billService;
	@Inject @Getter private BillerService billerService;
	@Inject private BillTransactionService billTransactionService;
	@Inject private BillCategoryService billCategoryService;
	@Inject private PasswordEncoder passwordEncoder;
	@Inject private AppUserService appUserService;
	@Inject private AppFilePathService appFilePathService;
	@Inject private AppUserDetailService appUserDetailService;
	@Inject private AppGroupService appGroupService;
	@Inject private AppGroupUserService appGroupUserService;
	@Inject private ChargeService chargeService;
	@Inject private AppCountryService appCountryService;
	@Inject private XUserService xUserService;
	@Inject private AlertNotificationService alertNotificationService;
	@Inject private XNotificationService xNotificationService;
	@Inject private BankService bankService;
	@Inject private BillerSettlementStrategyService billerSettlementStrategyService;
	@Inject private SettlementStrategyService settlementStrategyService;
	@Inject private AddressTypeService addressTypeService;
	@Inject private AppLgaService appLgaService;
	@Inject private AddressService addressService;
	@Inject private BillerTypeService billerTypeService;
	//@formatter:on

	@Inject private CurrencyService currencyService;

	private static final Logger LOGGER = LoggerFactory.getLogger(XBillerServiceImpl.class);

	@Override
	public Optional<List<BillTransaction>> searchBillTransactionByBillReference(String billReference) {
		return billTransactionService.getRepository().searchForTransactionByReferenceId(billReference,
				AppConstant.PaymentStatus.NOT_PAID);
	}

	@Override
	public Optional<List<Bill>> findBillTemplatesByBillerId(Biller billerId){

		return billService.getRepository().findBillByBillerId(billerId.getId());
	}


	@Override
	public ApiRegisteredNgo biller2RegisteredNgo(Biller biller) {
		return ApiRegisteredNgo.builder()
				.id(biller.getId())
				.name(biller.getName())
				.build();
	}



	@Override
	public List<ApiRegisteredNgo> biller2RegisteredNgo(List<Biller> billers) {
		return  billers.stream()
				.map(this::biller2RegisteredNgo).collect(Collectors.toList());
	}

	//TODO
	//@PreAuthorize("hasRole('ROLE_BILLER')")
	@Override
	public void dummyMethod() {
		LOGGER.info("XXXX dummyMethod XXXXX");
	}

	@Override
	public Optional<Biller> selfSignUpBiller(SelfRegistrationDto selfRegistrationDto)
			throws Exception {

		LOGGER.debug("about to sign up new biller {} ", selfRegistrationDto.toString());

		AppUser existingUser = xUserService.findByEmailOrPhoneNumber(selfRegistrationDto.getPhoneNumber(),
				selfRegistrationDto.getEmail()
				);

		if(existingUser != null) throw new ModelAlreadyExistException("User already exists with email " +
				selfRegistrationDto.getEmail());



		LOGGER.debug("building default biller details");

		String senderId = selfRegistrationDto.getBusinessName()
				.replaceAll(" ", "");


		if(!StringUtils.isEmpty(senderId)){

			if(senderId.length() > 5){
				senderId = senderId.substring(0, 5);
			}
		}

		LOGGER.debug("generated sender id {} ", senderId);


		Optional<Biller> createdBiller = createBiller(BillerConsumerUserAccountDto.builder()
				.accountName("")
				.accountNumber("")
				.addressLine1("")
				.addressLine2("")
				.email(selfRegistrationDto.getEmail())
				.billerName(selfRegistrationDto.getBusinessName())
				.billerType(AppConstant.BillerType.COMMERCIAL)
				.firstName(selfRegistrationDto.getFirstName())
				.lastName(selfRegistrationDto.getLastName())
				.phoneNumber(selfRegistrationDto.getPhoneNumber())
				.password(ID.INSTANCE.generateRandomCharactersForPasswd(10))
				.middleName("")
				.city("")
				.senderId(senderId)
				.build(), null);

		if(createdBiller.isPresent()){

			LOGGER.debug("biller successfully created updating biller info to not activated ");
			createdBiller.get().setVerified(false);
			Biller updated = billerService.saveUpdate(createdBiller.get(),
					xUserService.getSystemAsCurrentLoggedInUser());

			LOGGER.debug("returning updated biller information");

			return Optional.of(updated);

		}

		return Optional.empty();
	}

	@Override
	public Optional<Biller> updateBillerSettlementAccount(String bankId, String accountNumber, String accountName, Biller biller, XCurrentAppUserDto xCurrentAppUserDto) {

		try{

			LOGGER.debug("about to update biller settlement account ");

			Optional<Bank> foundBank =  bankService.findByID(bankId);

			if(!foundBank.isPresent()){
				return Optional.empty();
			}

			biller.setBank(foundBank.get());
			biller.setAccountName(accountName);
			biller.setAccountNumber(accountNumber);

			Biller updated = billerService.saveUpdate(biller, xCurrentAppUserDto);

			if(updated != null){

				LOGGER.debug("successfully updated biller information");

				return Optional.of(updated);

			}else return Optional.empty();


		}catch (Exception e){
			return Optional.empty();
		}

	}

	@Override
	@Transactional
	public Optional<Biller> createBiller(BillerConsumerUserAccountDto billerConsumerUserAccountDto
			, XCurrentAppUserDto xCurrentAppUserDto) {
		//1. Create AppGroup by making the first call to the
		//  AppGroup Service with the Biller Reference

		LOGGER.debug("about to save the new biller {}" , billerConsumerUserAccountDto.getBillerName());
		Optional<AppGroup> appGroup
				= appGroupService.findByID(AppConstant.GroupConstant.BILLER);

		Optional<AddressType> addressType =
				addressTypeService.findByID(AppConstant.AddressType.OFFICE);

		Optional<AppLga> foundLga = (billerConsumerUserAccountDto.getLgaId() != null) ?
				appLgaService
				.findByID(billerConsumerUserAccountDto.getLgaId()) : Optional.empty();

		LOGGER.debug("preparing the biller type");

		if(billerConsumerUserAccountDto.getBillerType() == null){

			billerConsumerUserAccountDto.setBillerType(AppConstant.BillerType.COMMERCIAL);
		}


		Optional<BillerType> foundBillerType = billerTypeService
				.findByID(billerConsumerUserAccountDto.getBillerType());



		LOGGER.debug("building the address dto object");
		//save the biller address
		Address address =
				Address.builder()
						.address1(billerConsumerUserAccountDto.getAddressLine1())
						.address2(billerConsumerUserAccountDto.getAddressLine2())
						.city(billerConsumerUserAccountDto.getCity())
						.status(AppConstant.NEW_ENTITY)
						.addressType((addressType.isPresent()) ? addressType.get() : null)
						.appLga((foundLga.isPresent()) ? foundLga.get() : null)
						.build();

		address = addressService.saveNew(address, xCurrentAppUserDto);

		LOGGER.debug("finished saving new address");
		//2. Call the createAppUser() on the xUserService and obtain the AppUser object
		Optional<AppUser> user = xUserService.createAppUser(billerConsumerUserAccountDto.getEmail(),
				billerConsumerUserAccountDto.getPassword(),
				billerConsumerUserAccountDto.getPhoneNumber(),
				billerConsumerUserAccountDto.getFirstName(),
				billerConsumerUserAccountDto.getMiddleName(),
				billerConsumerUserAccountDto.getLastName(),
				billerConsumerUserAccountDto.getFileName(),
				billerConsumerUserAccountDto.getFileType(),
				billerConsumerUserAccountDto.getAddressLine1(),
				appGroup.get(),
				xCurrentAppUserDto);

		//Create the app file path for the biller logo
		LOGGER.debug("about to save new app file path ");

		//2. Build and Create the App File Path
		AppFilePath appFilePath = AppFilePath.builder()
				.fileName((billerConsumerUserAccountDto.getFileName() == null || billerConsumerUserAccountDto.getFileName().isEmpty()) ? "cwg" : billerConsumerUserAccountDto.getFileName())
				.fileType((billerConsumerUserAccountDto.getFileType() == null || billerConsumerUserAccountDto.getFileType().isEmpty()) ? "jpg" : billerConsumerUserAccountDto.getFileType())
				.verified(false)
				.status(AppConstant.NEW_ENTITY)
				.build();
		// Make the second call to save the AppFilePath
		AppFilePath afp = appFilePathService.saveNew(appFilePath, xCurrentAppUserDto);


		LOGGER.debug("finished saving new appfile path");
		//6. Build, Create and Save the Biller
		Biller biller = Biller.builder()
				.description(billerConsumerUserAccountDto.getBillerDescription())
				.name(billerConsumerUserAccountDto.getBillerName())
				.appFilePath(afp)
				.accountName(billerConsumerUserAccountDto.getAccountName())
				.accountNumber(billerConsumerUserAccountDto.getAccountNumber())
				.address(address)
				.senderId(billerConsumerUserAccountDto.getSenderId())
				.billerType((foundBillerType.isPresent())? foundBillerType.get() : null)
				.appUser(user.get())
				.status(AppConstant.NEW_ENTITY)
				.build();


		LOGGER.debug("about to add the bank payment details for the biller {} ",
				billerConsumerUserAccountDto.getBillerName());

		if(billerConsumerUserAccountDto.getBankId() != null){

			//find bank record selected
			Optional<Bank> bank = bankService.findByID(billerConsumerUserAccountDto
					.getBankId());
			if(bank.isPresent()){
				biller.setBank(bank.get());
			}

		}

		LOGGER.debug("about saving new biller object");
		//save the Biller
		Biller createdBiller = billerService.saveNew(biller, xCurrentAppUserDto);

		LOGGER.debug("finished saving new biller object");
		SettlementStrategy settlementStrategy = null;

		LOGGER.debug("building default settlement strategy");
		//strategy selected, attempting to find selected strategy
		if(billerConsumerUserAccountDto.getSettlementStrategyId() != null){

			Optional<SettlementStrategy> foundStrategy =
								settlementStrategyService.findByID(billerConsumerUserAccountDto
										.getSettlementStrategyId());

			if(foundStrategy.isPresent()){
				settlementStrategy = foundStrategy.get();
			}
		}


		if(settlementStrategy == null){
			LOGGER.debug("using default settlement strategy t+1 as none was specified");
			Optional<SettlementStrategy> tplusOneStrategy =
					settlementStrategyService.findByID(AppConstant.SettlementStrategy.T_PLUS_ONE);

			if(tplusOneStrategy.isPresent()){
				settlementStrategy = tplusOneStrategy.get();
			}

		}


		//create a settlement strategy for the biller based on inserted record
		BillerSettlementStrategy billerSettlementStrategy
				= BillerSettlementStrategy.builder()
				.settlementStrategy(settlementStrategy)
				.status(AppConstant.NEW_ENTITY)
				.biller(createdBiller)
				.build();

		LOGGER.debug("about to save settlement strategy for biller");
		billerSettlementStrategyService.saveNew(billerSettlementStrategy, xCurrentAppUserDto);

		LOGGER.debug("finished saving settlement strategy for biller");


		//edited by chidum to add new alert notification service

		LOGGER.debug("sending new user alert notification to user");

		try{

			xUserService.sendNewUserActivationEmail(user.get(), xCurrentAppUserDto);


		}catch (Exception e){

			LOGGER.error(e.getMessage());
		}

		//Give back the successfully created Biller
		return Optional.of(createdBiller);
	}

	@Override
	public Optional<BillCategory> createBillCategory(BillCategory billCategory, XCurrentAppUserDto xCurrentAppUserDto) {
		return null;
	}

	@Override
	public Optional<List<BillCategory>> getAllBillCategory() {
		return Optional.of(billCategoryService.findAll());
	}

	@Override
	public boolean checkBillByBillNameAvalability(String billName, String billerId) {
		return billService.getRepository().findBillByBillName(billName, billerId).isPresent();
	}

	@Override
	public Optional<Bill> getBillByNameAndBiller(String billName, String billerId) {
		return billService.getRepository().findBillByBillName(billName, billerId);
	}

	@Override
	public Optional<Charge> findChargeByBillerIdAndName(String billerId, String name) {
		return chargeService.getRepository().findChargeByBillerIdAndName(billerId, name);
	}

	@Override
	public Optional<Biller> findBillerByUserId(String userId) {
		return billerService.getRepository().findBillerByUserId(userId);
	}

	@Override
	public Optional<List<Charge>> findChargeByBiller(String billerId) {
		return chargeService.getRepository().findChargesByBillerId(billerId);
	}

	private Optional<Currency> getChargeCurrency(ChargeDto chargeDto){

		Optional<Currency> currency = currencyService.findByID(AppConstant.Currency.NAIRA);

		if(chargeDto.getCurrencyId() != null){

			Optional<Currency> found =
					currencyService.findByID(chargeDto.getCurrencyId());

			if(found.isPresent()){
				currency = found;
			}
		}

		return currency;
	}
	@Override
	public Optional<ChargeDto> createCharge(ChargeDto chargeDto, XCurrentAppUserDto xCurrentAppUserDto) {

		Optional<Currency> currency = getChargeCurrency(chargeDto);


		// 1. Build/Construct the Charge
		Charge charge = Charge.builder()
				.name(chargeDto.getName())
				.amount(chargeDto.getAmount())
				.currency((currency.isPresent())?currency.get() : null)
				.hidden(false)
				.biller(billerService.findByID(chargeDto.getBillerId()).get())
				.status(AppConstant.NEW_ENTITY)
				.build();


		// 2. Persist the Charges details
		Charge charge1 = chargeService.saveNew(charge, xCurrentAppUserDto);

		return Optional.of(chargeService.entity2DTO(charge1));
	}

	@Override
	public Optional<List<ChargeDto>> createCharge(List<ChargeDto> chargeDto, XCurrentAppUserDto xCurrentAppUserDto) {

		//1. Create a List of Charges
		List<Charge> chargeList = new ArrayList<>();

		// 2. Iterate through, create the Bill Items, and add to a Set
		chargeDto.stream().forEach(chargeDto1 -> {

			Optional<Currency> currency = getChargeCurrency(chargeDto1);

			chargeList.add(Charge.builder()
					.name(chargeDto1.getName())
					.currency((currency.isPresent())? currency.get() : null )
					.amount(chargeDto1.getAmount())
					.hidden(false)
					.biller(billerService.findByID(chargeDto1.getBillerId()).get())
					.status(AppConstant.NEW_ENTITY)
					.build());
		});

		// 3. Persist the charge list
		List<Charge> chargeList1 = chargeService.saveNew(chargeList, xCurrentAppUserDto);

		//4. Give the List of Charges
		return Optional.of((List<ChargeDto>) chargeService.entities2DTOs(chargeList1));
	}
}
