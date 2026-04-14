package com.cwg.billsnpay.service.main.impl;

import com.cwg.billsnpay.domain.Bill;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.service.UploadedBillTemplateDto;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.validation.constraints.NotNull;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 30, 2016  1:34 PM
 * -------------------------------------------------------------
 */
public class XXBillFileManagerServiceImpl {

	private static final String BILL_START_DATE = "Bill start date (dd/MM/YYYY)";
	private static final String BILL_END_DATE = "Bill end date (dd/MM/YYYY)";
	private static final String BILL_DUE_DATE = "Bill due date (dd/MM/YYYY)";

	private static final String MEMBER_PHONE_NUMBER = "MSISDN/Member Phone Number";

	private static Logger LOGGER = LoggerFactory.getLogger(XXBillFileManagerServiceImpl.class);

	public static void main(String[] args) throws IOException {

		XXBillFileManagerServiceImpl service = new XXBillFileManagerServiceImpl();
		final List<String> dynamicBillColumnHeaders = Arrays.asList("PTA", "Tuition");

		List<String> listFinalColumnHeaders = new ArrayList<>();

		listFinalColumnHeaders.addAll(getStaticColumnHeaders());
		listFinalColumnHeaders.addAll(dynamicBillColumnHeaders);

		service.createBillTemplate(true, dynamicBillColumnHeaders.size(), "Deeede - "+ new Date(), "Feeede", listFinalColumnHeaders);

	}


	public UploadedBillTemplateDto uploadBillTemplate(Bill bill, InputStream fileInputStream) throws IOException {
		return null;
	}

	public File downloadBillTemplate(@NotNull Bill bill) throws IOException {


		// create a new file
		FileOutputStream out = new FileOutputStream("workbook.xls");
// create a new workbook
		Workbook wb = new HSSFWorkbook();
// create a new sheet
		Sheet s = wb.createSheet();

		Row r = null;
// declare a cell object reference
		Cell c = null;
// create 3 cell styles
		CellStyle cs = wb.createCellStyle();
		CellStyle cs2 = wb.createCellStyle();
		CellStyle cs3 = wb.createCellStyle();
		DataFormat df = wb.createDataFormat();
// create 2 fonts objects
		Font f = wb.createFont();
		Font f2 = wb.createFont();

		//set font 1 to 12 point type
		f.setFontHeightInPoints((short) 12);
//make it blue
		f.setColor((short) 0xc);
// make it bold
//arial is the default font
		f.setBoldweight(Font.BOLDWEIGHT_BOLD);

		//cs3.setDataFormat(HSSFDataFormat.getBuiltinFormat());


		wb.setSheetName(0, "Info - Page");


		return null;
	}

	private static final List<String> getStaticColumnHeaders() {

		final List<String> strings = Arrays.asList(
				"Member Registration Number", "Member First Name", "Member Last Name",
				"Name to appear on Invoice", "Member Address", MEMBER_PHONE_NUMBER,
				"Member Email", BILL_START_DATE, BILL_DUE_DATE
//				,BILL_END_DATE
		);
		return strings;
	}

	private Workbook workBook = new HSSFWorkbook();  // or new XSSFWorkbook();

	private File createBillTemplate(boolean billIsDynamic, int dynamicBillLineItemCount,
	                                       String workBookName, String sheetName, List<String> columnHeaders)
			throws IOException {

		CreationHelper createHelper = workBook.getCreationHelper();
		if (workBookName == null) throw new IllegalArgumentException("The excel work book name can not null");

		// create Sheet object
		// sheet name must not exceed 31 characters. The name must not contain 0x0000, 0x0003, colon(:), backslash(\),
		// asterisk(*), question mark(?), forward slash(/), opening square bracket([), closing square bracket(])
		if (sheetName == null) {
			throw new IllegalArgumentException("The excel sheet name can not null");
		}
		sheetName = sheetName.trim();
		if (sheetName.length() > 31)
			sheetName = sheetName.substring(0, 31);

		//
		Sheet sheet = workBook.createSheet("Help Page");

		// Create first rowHeader. Rows are 0 based.
		Row rowHeader = sheet.createRow((short) 0);
		Row rowDummyColumnx = sheet.createRow((short) 1);
		// Create a new font and alter it.
		Font font = workBook.createFont();
		font.setFontHeightInPoints((short) 11);
		font.setFontName("Calibri (Body)");//Arial
		font.setBold(true);
		font.setColor(HSSFColor.BLACK.index);

		// Fonts are set into a headerStyle so create a new one to use.
		HSSFCellStyle exclusionCellStyle = (HSSFCellStyle) workBook.createCellStyle();

		HSSFCellStyle headerStyle = (HSSFCellStyle) workBook.createCellStyle();
		headerStyle.setAlignment(headerStyle.ALIGN_CENTER);
//		headerStyle.setAlignment(HorizontalAlignment.CENTER);
		headerStyle.setFont(font);

		headerStyle.setBorderBottom(CellStyle.BORDER_THIN);
		headerStyle.setBorderLeft(CellStyle.BORDER_THIN);
		headerStyle.setBorderRight(CellStyle.BORDER_THIN);
		headerStyle.setBorderTop(CellStyle.BORDER_THIN);

		headerStyle.setVerticalAlignment(CellStyle.VERTICAL_CENTER);
		headerStyle.setAlignment(CellStyle.ALIGN_CENTER);

		for (int i = 0; i < columnHeaders.size(); i++) {

			//handle special formatting
			//treat phone number columns as text and not numbers
			LOGGER.debug("i {}, columnHeaders {}", i, columnHeaders.get(i));

			final Cell cellA1 = rowHeader.createCell(i);
			cellA1.setCellValue(columnHeaders.get(i));
			cellA1.setCellStyle(headerStyle);

		}



		sss(billIsDynamic, dynamicBillLineItemCount, columnHeaders);

		final File finalFile = new File(workBookName + AppConstant.ExcelExtension.EXCEL_EXT_XLS);
		FileOutputStream fileOut = new FileOutputStream(finalFile);
		//FileOutputStream fileOut = new FileOutputStream(workBookName + AppConstant.ExcelExtension.EXCEL_EXT_XLS);
		workBook.write(fileOut);
		fileOut.close();


		return finalFile;

	}

	private void sss( boolean billIsDynamic, int dynamicBillLineItemCount, List<String> columnHeaders){
		Sheet sheet = workBook.createSheet();
		workBook.setSheetName(1, "Data Sheet");
		sheet.setSelected(true);

		Row rowDummyColumn = sheet.createRow((short) 0);
		HSSFCellStyle headerStyle = (HSSFCellStyle) workBook.createCellStyle();

		//set dummy now...
		for (int i = 0; i < columnHeaders.size(); i++) {
			final Cell cellA1 = rowDummyColumn.createCell(i);
			//LOGGER.debug("current i is {}", i);

			if (columnHeaders.get(i).equalsIgnoreCase(MEMBER_PHONE_NUMBER)) {
				DataFormat fmt = workBook.createDataFormat();
				headerStyle = (HSSFCellStyle) workBook.createCellStyle();
				headerStyle.setDataFormat(fmt.getFormat("@"));
				sheet.setDefaultColumnStyle(i, headerStyle);
			}
			if(columnHeaders.get(i).equalsIgnoreCase(BILL_START_DATE)){
				DataFormat fmt = workBook.createDataFormat();
				headerStyle = (HSSFCellStyle) workBook.createCellStyle();
				headerStyle.setDataFormat(fmt.getFormat("dd-mm-yyyy"));
				sheet.setDefaultColumnStyle(i, headerStyle);
			}
			cellA1.setCellValue(getDummyFileRowData(billIsDynamic, dynamicBillLineItemCount).get(i));

		}

	}



	static List<String> getDummyFileRowData(boolean isDynamic, int dynamicBillLineItemCount) {
		//Member Registration Number	Member First Name	Member Last Name	Name to appear on Invoice
		// Member Address	MSISDN/Member Phone Number	Member Email
		// Bill start date (dd/MM/YYYY)	Bill due date (dd/MM/YYYY)	Clem - Amount

		//TODO: remove hardcoded example
		List<String> dummyFileHeaderWithStatic
				= Arrays.asList("SN001",
				"Clement", "Ojo",
				"Clement N. Ojo",
				"Lekki, Lagos",
				"+2348031234567",
				"clement.ojo@icloud.com",
				"28/10/2016",
//				"10/28/2016",
//				"28-Oct-16",
				"27/11/2016"
		);
		if (!isDynamic) {
			return dummyFileHeaderWithStatic;
		}

		if (dynamicBillLineItemCount <= 0) {
			throw new IllegalArgumentException("Cannot continue as there is no specified bill line item for this bill.");
		}
		List<String> dynamicList = new ArrayList<>();

		dynamicList.addAll(dummyFileHeaderWithStatic);

		for (int i = 0; i < dynamicBillLineItemCount; i++) {
			dynamicList.add("500.55");
		}
		LOGGER.debug("this is the final list");

		//loggerUtil.logData(dynamicList);
		return dynamicList;

	}
}
