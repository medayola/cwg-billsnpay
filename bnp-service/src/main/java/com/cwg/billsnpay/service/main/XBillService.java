package com.cwg.billsnpay.service.main;

import com.cwg.billsnpay.domain.Bill;
import com.cwg.billsnpay.domain.BillItem;
import com.cwg.billsnpay.domain.BillTransaction;
import com.cwg.billsnpay.domain.Biller;
import com.cwg.billsnpay.dto.domain.BillDto;
import com.cwg.billsnpay.dto.service.CustomBillDto;
import com.cwg.billsnpay.dto.service.CustomDonationBillDto;
import com.cwg.billsnpay.dto.service.CustomSentBillReport;
import com.cwg.billsnpay.exception.ModelAlreadyExistException;
import com.cwg.billsnpay.exception.ModelNotFoundException;
import com.cwg.billsnpay.security.domain.XCurrentAppUserDto;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 16, 2016  7:53 PM
 * -------------------------------------------------------------
 */
public interface XBillService {

	Optional<List<BillTransaction>> findUnpaidBillTransactionByBillReferenceOrMemberId(String billReference);

	/**
	 * this gets the bill tranx,
	 * the corresponding bill and the bill line items.
	 *
	 * @param userId
	 * @return
	 */
	Collection<BillTransaction> findBillTransactionsForUser(String userId);

	/**
	 * Creates the bill from an aggregation of the bill components
	 * @param customBillDto
	 * @param xCurrentAppUserDto
	 * @return
	 */
	Optional<Bill> createBill(CustomBillDto customBillDto, XCurrentAppUserDto xCurrentAppUserDto);

	/**
	 * Creates the bill from an aggregation of the bill components
	 * @param customBillDto
	 * @param xCurrentAppUserDto
	 * @return
	 */
	Optional<Bill> updateBillTemplate(CustomBillDto customBillDto, XCurrentAppUserDto xCurrentAppUserDto);

	Object[] findBillItemNamesForBill(String billId);

	Optional<Bill> findBillWithBillTypeRef(String id);

	Optional<List<BillItem>> findBillItemByBill(Bill bill);

	Optional<Bill> updateBillTemplate(String templateId, String billId, XCurrentAppUserDto xCurrentAppUserDto) throws Exception;

	CustomSentBillReport getSentBillReport(Bill bill);

	List<CustomDonationBillDto> bills2DonationDtos(List<Bill> bills);

	CustomDonationBillDto bill2DonationDto(Bill bill);

	List<CustomDonationBillDto> findCreatedDonations(Biller biller);

	BillDto updateBillRevenueStrategy(String billId,
									  String sysRevenueTypeId,
									  BigDecimal revenueAmount,
									  BigDecimal discountAmount,
									  XCurrentAppUserDto xCurrentAppUserDto)
			throws Exception;

	Optional<Bill>
	updateBillNotificationTemplates(String billId, String receiptTemplateId, String invoiceTemplateId,
									XCurrentAppUserDto xCurrentAppUserDto)
			throws Exception;

	Bill createDonation(String donationName, String description, String url, String billerId, XCurrentAppUserDto xCurrentAppUserDto) throws ModelAlreadyExistException, ModelNotFoundException;
}
