package com.cwg.billsnpay;

import com.cwg.billsnpay.domain.Bill;
import org.junit.Test;

import java.io.IOException;
import java.util.Optional;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 26, 2016  11:59 AM
 * -------------------------------------------------------------
 */
public class FileManagerServiceTest extends AbstractBaseTest {

	@Test
	public void testBillTrnxFileUpload() throws IOException {
//		FileInputStream file
//				= new FileInputStream("/usr/local/_development/_workspaces/eclipse_workspace/bills-and-pay/workBookNameBnP.xls");
//				= new FileInputStream("/usr/local/_development/_workspaces/eclipse_workspace/bills-and-pay/bnp-web/WB-Name62249646884211775635.xls");
//				= new FileInputStream("/usr/local/_development/_workspaces/eclipse_workspace/bills-and-pay/src/main/webapp/upload/bill/template/one point bill template 27-Nov-2016 04-53-10 PM.xls");
//				= new FileInputStream("/usr/local/_development/_workspaces/eclipse_workspace/bills-and-pay/src/main/webapp/upload/bill/template/one point bill template 27-Nov-2016 06-28-01 PM.xls");

//		Optional<Bill> bill = billService.findByID("745313BFB18449CCB5975EB87C9FD65D");

		Optional<Bill> bill = billService.findByID("71C1B4714884491E944637B92AB7AA6F");
//////
//		final UploadedBillTemplateDto templateDto
//				= xBillFileManagerService.uploadBillTemplate(bill.get(), file);
//
//		final List<UploadedFileRowDto> uploadedFileRowDtos = templateDto.getUploadedFileRowDtos();
//		uploadedFileRowDtos.forEach(System.err::println);

//		System.err.println();
//		System.err.println();
//		System.err.println();
//		System.err.println(templateDto);
//
//		//final Object[] billItemNamesForBill = xBillService.findBillItemNamesForBill(bill.get().getId());

		xBillFileManagerService.downloadBillTemplate(bill.get());


//		for (Object o : billItemNamesForBill) {
//			System.out.println("00000 " + o.toString());
//		}

//		Optional<Bill> bill2 = billService.findByID("04FA46A89CC04DA982A5178C537054ED");
//		final Bill bill1 = bill2.get();
//		final BillDto billDto = billService.entity2DTO(bill1);
//		loggerUtil.logData(billDto);


//		System.err.println(uploadedFileRowDtos);
		//xBillFileManagerService.uploadBillTemplate("")
		//xBillFileManagerService.downloadBillTemplate("WB-Name"+generateUniqueId(), "SheetName-"+generateUniqueId());
	}
}
