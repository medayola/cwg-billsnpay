package com.cwg.billsnpay.service.main;

import com.cwg.billsnpay.domain.*;
import com.cwg.billsnpay.dto.domain.BillTransactionDto;
import com.cwg.billsnpay.dto.domain.PaymentDto;
import com.cwg.billsnpay.dto.domain.SwitchBillPaymentDto;
import com.cwg.billsnpay.dto.service.AdhocServiceRequest;
import com.cwg.billsnpay.dto.service.CustomPaymentMethodDto;
import com.cwg.billsnpay.dto.service.PaymentReceiptDto;
import com.cwg.billsnpay.exception.CurrencyConversionRateNotFoundException;
import com.cwg.billsnpay.security.domain.XCurrentAppUserDto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * @Author Josiah Adetayo
 * @Email j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created November 11/16/2016 10:07 PM
 */
public interface XPaymentService {


	void sendConsumerPaidAlert(BillTransaction billTransaction);

	boolean hasPaymentBeenLogged(BillTransaction billTransaction);

	BigDecimal convertAmountToNaira(BigDecimal amount, Currency currency) throws CurrencyConversionRateNotFoundException;

	BigDecimal calculateSwitchCharges(String paymentTypeId, BigDecimal amount);


	PaymentReceiptDto processAndSaveSuccessfulSwitchResponse(SwitchBillPaymentDto switchBillPayment1,
															 String amount_paid,
															 ServiceTemp serviceTemp,
															 XCurrentAppUserDto xCurrentAppUserDto);


	PaymentReceiptDto processAndSaveSuccessfulSwitchResponse(SwitchBillPaymentDto switchBillPayment,
														   String amount_paid,
														   AdhocServiceRequest service,
														   boolean updateBillRef,
														   XCurrentAppUserDto xCurrentAppUserDto);



	PaymentReceiptDto processAndSaveSuccessfulSwitchResponse(SwitchBillPaymentDto switchBillPayment1,
														    String amount_paid,
														    DonationTemp donationTemp,
															XCurrentAppUserDto xCurrentAppUserDto);


	BigDecimal getProcessingFeeOffset(String paymentTypeId, BigDecimal amount);

	Optional<Payment> getLastPaymentRecord(BillTransaction billTransaction);
	/**
	 * Records the new payment details and updates the bill transaction status
	 * @param paymentDto
	 * @param xCurrentAppUserDto
	 * @return
	 */
	Optional<BillTransactionDto>
	createPaymentRecordAndUpdateBillTransactionStatus(PaymentDto paymentDto,
													  AdhocServiceRequest service,
													  XCurrentAppUserDto xCurrentAppUserDto);

	/**
	 * This generates transaction number, stores the switch bill payment details,
	 * and returns the unique transaction number
	 * @param switchBillPaymentDto
	 * @param xCurrentAppUserDto
	 * @return
	 */
	Optional<SwitchBillPaymentDto> saveSwitchBillPaymentTransaction(SwitchBillPaymentDto switchBillPaymentDto,
																		   XCurrentAppUserDto xCurrentAppUserDto);

	/**
	 * Update the Switch Bill Payment details that was saved before control was handed
	 * over to the switch/payment processor
	 * @param switchBillPaymentDto
	 * @param xCurrentAppUserDto
	 * @return
	 */
	Optional<SwitchBillPaymentDto> updateSwitchBillPaymentByTransaction(SwitchBillPaymentDto switchBillPaymentDto,
																		XCurrentAppUserDto xCurrentAppUserDto,
																		boolean updateBillRef
																		);

	/**
	 * Retrieves the selected Payment Switch that was selected based on the transaction Id
	 * @param transactionId
	 * @return
	 */
	Optional<SwitchBillPaymentDto> findSwitchBillPaymentByTransaction(String transactionId);

	/**
	 * Retrieves the selected Payment Switch that was selected based on the Bill Reference
	 * @param billRef
	 * @return
	 */
	Optional<List<SwitchBillPaymentDto>> findSwitchBillPaymentByBillRef(String billRef);

	/**
	 * Retrieves all the payment method available, along with it's file/logo referred file
	 * @return
	 */
	Optional<List<CustomPaymentMethodDto>> getAllPaymentMethodWithFilePathRef();

	List<CustomPaymentMethodDto> getAllPaymentMethodSupportingCurrency(String currencyId);


	String generateSwitchTransactionId();
}
