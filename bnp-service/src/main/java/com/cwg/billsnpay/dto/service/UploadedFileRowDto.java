package com.cwg.billsnpay.dto.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 23, 2016  11:33 AM
 * -------------------------------------------------------------
 */
@Data
@Builder
@AllArgsConstructor
public class UploadedFileRowDto implements Serializable {

	private static final long serialVersionUID = -5942385663779226831L;

	private String memberRegistrationNumber;
	private boolean memberRegistrationNumberValid;

	private String memberFirstName;
	private boolean memberFirstNameValid;

	private String memberLastName;
	private boolean memberLastNameValid;

	private String nameToAppearOnInvoice;
	private boolean nameToAppearOnInvoiceValid;

	private String memberAddress;
	private boolean memberAddressValid;

	private String phoneNumber;
	private boolean phoneNumberValid;

	private String email;
	private boolean emailValid;

	private Date billStartDate2;
	private String billStartDate;
	private boolean billStartDateValid;

	private String billDueDate;
	private boolean billDueDateValid;

	private String billEndDate;
	private boolean billEndDateValid;

	private UploadedFileRowValidator uploadedFileRowValidator;

	//added as a hack for the upload pledge, will be used to get the pledge and
	//save a log of the saved transactions
	private String userDonorPledgeId;

	private HashMap<String, BigDecimal> dynamicBillItems;

	private LinkedHashMap<String, String> extraInvoiceData;


	private BigDecimal amountPayable;


	@Data
	@Builder
	@AllArgsConstructor
	public static class UploadedFileRowValidator implements Serializable {

		private static final long serialVersionUID = 186310648156313964L;

		private boolean rowValid;

		private String failureReason;

	}

}
