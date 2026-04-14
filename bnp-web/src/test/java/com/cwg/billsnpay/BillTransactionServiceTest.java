package com.cwg.billsnpay;

import com.cwg.billsnpay.domain.AppUser;
import com.cwg.billsnpay.domain.BillTransaction;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * @author : Josiah Adetayo
 * @email :: j.adetayo@bcs.org.com, josiah.adetayo@cwlgroup.com
 * @date ::: November 16, 2016  9:46 PM
 * -------------------------------------------------------------
 */
public class BillTransactionServiceTest extends AbstractBaseTest {

	private static final Logger LOGGER = LoggerFactory.getLogger(BillTransactionServiceTest.class);

	//@Test
	public void contextLoads() {

	}
/*
	@Test
	public void testGetFailedServiceTran(){

		Optional<Bill> foundBill = billService.findByID("58238D1C51C64224ACEF5852AFEE7790");


		LOGGER.debug("about to find all transactions that are pending trans" );

		List<BillTransaction> foundTransactions =
				billTransactionService.getRepository().findAllPaidUnfufilledServiceRequests(foundBill.get());

		LOGGER.debug("about to assert");

		LOGGER.debug("about to get the size {} ", foundTransactions.size());

		Assert.assertNotEquals(0, foundTransactions.size());

	}*/
	@Test
	public void testBillCancellation(){

		boolean kk =
				xBillTransactionService.cancelBillTransaction("AND-BGU19029111", getXCurrentAppUserDto("a@m.com", "2"));

		LOGGER.debug("count of found {} ", kk);

	}

	//@Test
	public void testFindTran(){

		billTransactionService.getRepository().findByMemberId("10002");

		Optional<List<BillTransaction>> kk =
				xBillService.findUnpaidBillTransactionByBillReferenceOrMemberId("10002");

		LOGGER.debug("count of found {} ", kk.get().size());

	}

	//@Test
	public  void testEmailExist() {
		Optional<AppUser> appUser = appUserService.getRepository()
				.findOneByPhoneNumber("08091871598");



		LOGGER.debug("Found user {}", appUser.get().getId());
	}

	//@Test
	//@Transactional
//	@Rollback(true)
	public void testBillTrasactionIsCreatedService() {
/*

		UploadedFileRowDto ufr =  UploadedFileRowDto.builder().build();
		ufr.setBillDueDate("01/07/2016");
		ufr.setBillEndDate("30/07/2016");
		ufr.setBillStartDate("31/07/2016");
		ufr.setPhoneNumber("08140778899");
		ufr.setEmail("francis.okechukwu@cwg-plc.com");
        ufr.setMemberFirstName("Mr Francis");
        ufr.setMemberLastName("Okechukwu");
        ufr.setMemberAddress("Cameron Street");
        ufr.setNameToAppearOnInvoice("FO");
        ufr.setMemberRegistrationNumber("WE09098767");


		List<UploadedFileRowDto> uploadedFileRowDtos = new ArrayList<>();
		uploadedFileRowDtos.add(ufr);

		Optional<Bill> bill = billService.findByID("745313BFB18449CCB5975EB87C9FD65D");

		UploadedBillTemplateDto uploadedBillTemplateDto
				= UploadedBillTemplateDto.builder()
				.uploadedFileRowDtos(uploadedFileRowDtos)
				.bill(bill.get())
				.build();

		List<UploadedFileRowDto> uploadedFileRowDtoList = xBillTransactionService
				.uploadBillTransactions(uploadedBillTemplateDto, null);

		//Optional<Bill> billOptional = xBillService.createBill(customBillDto, getXCurrentAppUserDto("b@b.com", "1"));

		// Persist the bill Items
		//List<BillItem> billItemList = billItemService.saveNew(billItems, getXCurrentAppUserDto("a@a.com", "1"));
		System.err.println("" + ((uploadedFileRowDtoList != null)
				? "Bill Created"
				: "Bill Failed Creation"));
		Assert.assertNotNull("Bill Not Created", uploadedFileRowDtoList);
*/


	}

	//@Test
	public void testDashBoardCount() {
		long totalPaid = xBillTransactionService.getPaidBillByBiller("148F2BAB66C34668BD435CC91E65A571");
		long unPaidTotal = xBillTransactionService.getUnPaidBillByBiller("148F2BAB66C34668BD435CC91E65A571");
		BigDecimal totalVolume = xBillTransactionService.getTotalPaidTransactionVolumeByBiller("148F2BAB66C34668BD435CC91E65A571");
		BigDecimal totalUnPaidVolume = xBillTransactionService.getTotalUnPaidTransactionVolumeByBiller("148F2BAB66C34668BD435CC91E65A571");

		System.err.println("Paid Total Count: "+totalPaid);
		System.err.println("UnPaid Total Count: "+unPaidTotal);
		System.err.println("Total Volume: "+totalVolume);
		System.err.println("UnPaid total Volume: "+totalUnPaidVolume);
	}

}
