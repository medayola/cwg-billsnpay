package com.cwg.billsnpay.service.main;

import com.cwg.billsnpay.domain.*;
import com.cwg.billsnpay.dto.api.ApiRegisteredNgo;
import com.cwg.billsnpay.dto.domain.ChargeDto;
import com.cwg.billsnpay.dto.service.BillerConsumerUserAccountDto;
import com.cwg.billsnpay.dto.service.SelfRegistrationDto;
import com.cwg.billsnpay.security.domain.XCurrentAppUserDto;
import org.springframework.security.access.annotation.Secured;

import java.util.List;
import java.util.Optional;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 16, 2016  7:53 PM
 * -------------------------------------------------------------
 */
public interface XBillerService {

	/**
	 * this gets the bill tranx, the corresponding bill and the bill line items.
	 *
	 * @param billReference
	 * @return
	 */
	Optional<List<BillTransaction>> searchBillTransactionByBillReference(String billReference);

	@Secured("ROLE_BILLER")
//	@PreAuthorize("hasRole('BILLER')")
//	@PreAuthorize("hasRole('ROLE_BILLER')")
	void dummyMethod();

	/**
	 * This method creates the a user, role(s) and biller and maps the app user
	 * to it's role and it's corresponding biller
	 * @param billerConsumerUserAccountDto
	 * @return
	 */
	Optional<Biller> createBiller(BillerConsumerUserAccountDto billerConsumerUserAccountDto,
								  final XCurrentAppUserDto xCurrentAppUserDto);

	Optional<Biller> updateBillerSettlementAccount(String bankId,
												   String accountNumber,
												   String accountName,
												   Biller biller,
												   XCurrentAppUserDto xCurrentAppUserDto);

	Optional<Biller> selfSignUpBiller(SelfRegistrationDto selfRegistrationDto)
			throws Exception;
	/**
	 * Create a new Bill Category
	 * @param billCategory
	 * @param xCurrentAppUserDto
	 * @return
	 */
	Optional<BillCategory> createBillCategory(BillCategory billCategory, final XCurrentAppUserDto xCurrentAppUserDto);

	/**
	 * Retrieves All the Bill Categories
	 * @return
	 */
	Optional<List<BillCategory>> getAllBillCategory();

	boolean checkBillByBillNameAvalability(String billName, String billerId);

	Optional<Bill> getBillByNameAndBiller(String billName, String billerId);

	Optional<Charge> findChargeByBillerIdAndName(String billerId, String name);

	Optional<Biller> findBillerByUserId(String userId);

	Optional<List<Charge>> findChargeByBiller(final String billerId);

	Optional<List<Bill>> findBillTemplatesByBillerId(Biller billerId);

	Optional<ChargeDto> createCharge(ChargeDto chargeDto, XCurrentAppUserDto xCurrentAppUserDto);

	Optional<List<ChargeDto>> createCharge(List<ChargeDto> chargeDto, XCurrentAppUserDto xCurrentAppUserDto);

	List<ApiRegisteredNgo> biller2RegisteredNgo(List<Biller> billers);

	ApiRegisteredNgo biller2RegisteredNgo(Biller biller);


}
