package com.cwg.billsnpay.service.main.impl;

import com.cwg.billsnpay.domain.Bill;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.service.UploadedBillTemplateDto;
import com.cwg.billsnpay.dto.service.UploadedFileRowDto;
import com.cwg.billsnpay.service.main.XBillFileManagerService;
import com.cwg.billsnpay.service.main.XBillService;
import com.cwg.billsnpay.util.LoggerUtil;
import org.apache.poi.hssf.usermodel.HSSFDateUtil;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.inject.Inject;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

import static org.apache.poi.ss.usermodel.Cell.CELL_TYPE_NUMERIC;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 23, 2016  4:33 AM
 * -------------------------------------------------------------
 * <p>
 * http://poi.apache.org/spreadsheet/quick-guide.html#NewWorkbook
 */
@Service
public class XBillFileManagerServiceImpl implements XBillFileManagerService {

	private static final String BILL_START_DATE = "Bill start date (dd/MM/YYYY)";
	private static final String BILL_END_DATE = "Bill end date (dd/MM/YYYY)";
	private static final String BILL_DUE_DATE = "Bill due date (dd/MM/YYYY)";

	private static final String MEMBER_PHONE_NUMBER = "MSISDN/Member Phone Number";


	private static Logger LOGGER = LoggerFactory.getLogger(XBillFileManagerServiceImpl.class);

	@Value("${excel.fileupload.validation.strict}")
	boolean excelFileuploadValidationStrict;

	@Value("${excel.file.download.path}")
	String excelFileDownloadPath;


	@Inject
	private XBillService xBillService;

	@Inject
	private LoggerUtil loggerUtil;

	private final List<String> getStaticColumnHeaders() {

		final List<String> strings = Arrays.asList(
				"Member Registration Number", "Member First Name", "Member Last Name",
				"Name to appear on Invoice", "Member Address", MEMBER_PHONE_NUMBER,
				"Member Email", BILL_START_DATE, BILL_DUE_DATE
//				,BILL_END_DATE
		);
		return strings;
	}

	@Override
	public UploadedBillTemplateDto uploadBillTemplate(Bill bill, InputStream fileInputStream) throws IOException {
		return extractBillTrnxInfoFromUploadedExcel(bill, fileInputStream);
	}


	private List<String> extractCustomExtraInvoiceData(Row row, int billItemColumnCount){

		int lastColumn = Math.max(row.getLastCellNum(), billItemColumnCount);

		List<String> headers = new ArrayList<>();

		try{

			for (int cn = billItemColumnCount; cn < lastColumn; cn++) {
				Cell c = row.getCell(cn, Row.RETURN_BLANK_AS_NULL);

				if (c != null) {
					LOGGER.debug("custom header cell value {}", c);
					String header = c.getStringCellValue();
					LOGGER.debug("header value is {} ", header);
					header = header.toLowerCase().replace(" ", "_");

					//check if it is an array
					headers.add(header);

				}
			}

		}catch (Exception e){

			LOGGER.error(e.getMessage());
			LOGGER.debug("guess this is as much headers i could find , they are of size {} ", headers.size());
		}

		LOGGER.debug("this is the size of headers passed {} ", headers.size());
		return headers;
	}

	private UploadedBillTemplateDto
	extractBillTrnxInfoFromUploadedExcel(Bill bill, InputStream fileInputStream) throws IOException {

		if (bill == null) {
			throw new IllegalArgumentException("Please specify a valid bill as bill cannot be null");
		}
		Bill billWithBillTypeRef = xBillService.findBillWithBillTypeRef(bill.getId()).orElseThrow(
				() -> new IllegalArgumentException("Please specify a valid bill as no bill " +
						"was found with that id " + bill.getId())
		);

		List<UploadedFileRowDto> infoList = new ArrayList<>();
		Workbook wb = null;
		List<String> extraCustomDataItemHeaders = new ArrayList<>();
		try {

			Object[] dynamicBillItemsArrFromDb = null;
			boolean isDynamic = false;

			int maxNoOfAllowedCols = 0;
			int maxNoOfAllowedCols4StaticBillTemplate = getStaticColumnHeaders().size();

			if (billWithBillTypeRef.getBillType().getId().equalsIgnoreCase(AppConstant.BillType.DYNAMIC)) {
				isDynamic = true;
				dynamicBillItemsArrFromDb = xBillService.findBillItemNamesForBill(billWithBillTypeRef.getId());
				maxNoOfAllowedCols = maxNoOfAllowedCols4StaticBillTemplate + dynamicBillItemsArrFromDb.length;
			} else {
				maxNoOfAllowedCols = maxNoOfAllowedCols4StaticBillTemplate;
			}
			//Object[] dynamicBillItemsArrFromDb = new Object[]{"PTA", "Tuition"};

			//Create a new work-book
			wb = new HSSFWorkbook(fileInputStream);

			Sheet sheet = wb.getSheetAt(0);
			boolean skipHeader = true;
			for (Row row : sheet) {
				if (skipHeader) {
					extraCustomDataItemHeaders = extractCustomExtraInvoiceData(row, maxNoOfAllowedCols);
					skipHeader = false;
					continue;
				}
				List<Cell> cells = new ArrayList<>();

				//because my excel sheet has max 9 columns, in case last column is
				//empty then row.getLastCellNum() will return 8
				int lastColumn = Math.max(row.getLastCellNum(), maxNoOfAllowedCols);

				LOGGER.debug("lastColumn {} ", lastColumn);

				if (excelFileuploadValidationStrict) {
					if (lastColumn > maxNoOfAllowedCols) {
						throw new IllegalArgumentException("The number of maximum columns in uploaded excel file " +
								"exceeds the columns specified. " + maxNoOfAllowedCols + " columns were generated " +
								"in excel template but " + row.getLastCellNum() +
								" columns were found in the excel file uploaded. Please correct and upload again.");
					}
				}

				LOGGER.debug("");

				for (int cn = 0; cn < lastColumn; cn++) {
					Cell c = row.getCell(cn, Row.RETURN_BLANK_AS_NULL);
//					Cell c = row.getCell(cn);
					cells.add(c);
					if (c != null) {
						LOGGER.debug("current cell value {}", c);
					}
				}
				LOGGER.debug("");
				UploadedFileRowDto info = extractUploadedFileRowDtoFromCell(cells, isDynamic, dynamicBillItemsArrFromDb,
						extraCustomDataItemHeaders);

				infoList.add(info);
			}

		} catch (IOException e) {
			e.printStackTrace();
			throw new IOException(e);
		} finally {
			if (wb != null) {
				try {
					wb.close();
				} catch (IOException e) {
					e.printStackTrace();
					throw new IOException(e);
				}

			}
		}
		boolean isFileUploadValid = true;

		final long errorCount = infoList.parallelStream()
				.filter(uploadedFileRowDto -> !uploadedFileRowDto.getUploadedFileRowValidator().isRowValid())
				.count();
		System.out.println("this is the count " + errorCount);

		for (UploadedFileRowDto uploadedFileRowDto : infoList) {
			if (!uploadedFileRowDto.getUploadedFileRowValidator().isRowValid()) {
				isFileUploadValid = false;
				break;
			}
		}

		UploadedBillTemplateDto templateDto
				= UploadedBillTemplateDto.builder()
				.bill(bill)
				.uploadedFileRowDtos(infoList)
				.fileUploadValid(isFileUploadValid)
				.errorCount(errorCount)
				.uploadedBillTrnxCount(infoList.size())
				.build();

		LOGGER.debug("templateDto \n{}", templateDto);
//		loggerUtil.logData(templateDto);

		return templateDto;

		/*//AFTER RESPONSE IS GOTTEN FROM JOSIAH
		final List<UploadedFileRowDto> billTransactions = xBillTransactionService.uploadBillTransactions(templateDto);

		UploadedBillTemplateDto returnedUploadedBillTemplateDto
				= UploadedBillTemplateDto.builder()
				.bill(bill)
				.uploadedFileRowDtos(billTransactions)
				.fileUploadValid(isFileUploadValid)
				.errorCount(errorCount)
				.uploadedBillTrnxCount(infoList.size())
				.build();

		return returnedUploadedBillTemplateDto;*/
	}

	private UploadedFileRowDto extractUploadedFileRowDtoFromCell(List<Cell> cells, boolean isDynamic,
	                                                             Object[] dynamicBillItemsArrFromDb,
																 List<String> extraInvoiceDataHeaders) {

		UploadedFileRowDto dto = UploadedFileRowDto.builder().build();

		UploadedFileRowDto.UploadedFileRowValidator validator;

		HashMap<String, String> extraInvoiceData = new HashMap<>();

		boolean isRowValid = true;
		String failureReason = "";


		final int rowSizeCount = cells.size();
		LOGGER.debug("cells.size() {}", rowSizeCount);

		//THIS BLOCK IS FOR A DYNAMIC TEMPLATE - START
		final int staticColSize = this.getStaticColumnHeaders().size();
		if (!cells.isEmpty()) {
			if (rowSizeCount > staticColSize) {
				LOGGER.debug("rowSizeCount > staticColSize");
//				LOGGER.debug("this exceeds 9 {}", cells.get(9).toString());
				LOGGER.debug("");
				if (isDynamic) {
					LOGGER.debug("bill is dynamic");
					LOGGER.debug("dynamicBillItemsArrFromDb.length {}", dynamicBillItemsArrFromDb.length);
					int addedDynamicBillItemsCount = dynamicBillItemsArrFromDb.length;
					if (addedDynamicBillItemsCount > 0) {

						LOGGER.debug("addedDynamicBillItemsCount > 0");
						final HashMap<String, BigDecimal> dynamicBillItems = new HashMap<>();

						for (int i = 0; i < addedDynamicBillItemsCount; i++) {
							int calculatedIndex = i + staticColSize;

							LOGGER.debug("calculatedIndex {}", calculatedIndex);
							final Cell dynamicCell = cells.get(calculatedIndex);
							LOGGER.debug("calculatedIndexValue -- {}", dynamicCell);
							LOGGER.debug("");

							if (dynamicCell != null) {
								switch (dynamicCell.getCellType()) {
									case Cell.CELL_TYPE_STRING:
										System.err.println("xx " + dynamicCell.getStringCellValue());
										try {
											dynamicBillItems.put(dynamicBillItemsArrFromDb[i].toString(),
													new BigDecimal(dynamicCell.getRichStringCellValue().toString()));
										} catch (NumberFormatException e) {
											LOGGER.error("Invalid value entered for amount - {}",
													dynamicCell.getStringCellValue());
											dynamicBillItems.put(dynamicBillItemsArrFromDb[i].toString(),
													new BigDecimal("0"));
											isRowValid = false;
											failureReason = "Invalid value entered for amount - " +
													dynamicCell.getStringCellValue();
										}

										break;
									case CELL_TYPE_NUMERIC:
										LOGGER.debug("CELL_TYPE_NUMERIC");
										if (DateUtil.isCellDateFormatted(dynamicCell)) {
											LOGGER.debug("CELL_TYPE_NUMERIC - DateUtil.isCellDateFormatted");
											System.err.println(dynamicCell.getDateCellValue());
										} else {
											LOGGER.debug("CELL_TYPE_NUMERIC - NO DateUtil.isCellDateFormatted");
											dynamicBillItems.put(dynamicBillItemsArrFromDb[i].toString(),
													new BigDecimal(dynamicCell.getNumericCellValue()));
											System.err.println(dynamicCell.getNumericCellValue());
										}
										break;
									default:
										System.out.println();
								}
							}

							dto.setDynamicBillItems(dynamicBillItems);
						}
					}
				}

			}
		}

		LinkedHashMap<String, String> extraInvoiceDataMap = new LinkedHashMap<>();

		//get all the custom headers if any exist
		if(extraInvoiceDataHeaders.size() > 0){

			LOGGER.debug("custom data headers exist will begin extraction");
			//calculating the start index of the extra data
			int extraDataStartIndex = staticColSize;
			if(isDynamic){
				extraDataStartIndex += dynamicBillItemsArrFromDb.length;
			}

			int headerIndex = 0;
			for(int i = extraDataStartIndex; i < (extraDataStartIndex + extraInvoiceDataHeaders.size()); i++){

				try{
					Cell cell = cells.get(i);

					String value;
					switch (cell.getCellType()){

						case Cell.CELL_TYPE_NUMERIC:

							BigDecimal bigDecimal = new BigDecimal(cell.getNumericCellValue());


							//value = AppConstant.decimalFormat.format(cell.getDateCellValue());
							if(extraInvoiceDataHeaders.get(headerIndex).contains("amount") ||
									extraInvoiceDataHeaders.get(headerIndex).contains("charge") ||
									extraInvoiceDataHeaders.get(headerIndex).contains("total")){

								value = AppConstant.decimalFormat.format(bigDecimal);
							}else
							value = new DecimalFormat("#.#").format(bigDecimal);
						break;

						default:
							value = cell.toString();

						break;

					}
					LOGGER.debug("string value of cell header {} is {} ",extraInvoiceDataHeaders.get(headerIndex),
							value);
					extraInvoiceDataMap.put(extraInvoiceDataHeaders.get(headerIndex), value);

				}catch (Exception e){

					LOGGER.error(e.getMessage());
					//add an empty string to show that value is empty
					extraInvoiceDataMap.put(extraInvoiceDataHeaders.get(headerIndex), "N/A");
				}

				headerIndex++;
			}


		}



		//THIS BLOCK IS FOR A DYNAMIC TEMPLATE - END

		Cell memberRegistrationNumberCell = cells.get(0);
		if (memberRegistrationNumberCell != null) {
			memberRegistrationNumberCell.setCellType(Cell.CELL_TYPE_STRING);
			dto.setMemberRegistrationNumber(memberRegistrationNumberCell.getStringCellValue().trim());
			dto.setMemberRegistrationNumberValid(true);
		} else {
			isRowValid = false;
			dto.setMemberRegistrationNumberValid(false);
		}

		Cell memberFirstNameCell = cells.get(1);
		if (memberFirstNameCell != null) {
			memberFirstNameCell.setCellType(Cell.CELL_TYPE_STRING);
			dto.setMemberFirstName(memberFirstNameCell.getStringCellValue().trim());
			dto.setMemberFirstNameValid(true);
		} else {
			isRowValid = false;
			dto.setMemberFirstNameValid(false);
		}

		Cell memberLastNameCell = cells.get(2);
		if (memberLastNameCell != null) {
			memberLastNameCell.setCellType(Cell.CELL_TYPE_STRING);
			dto.setMemberLastName(memberLastNameCell.getStringCellValue().trim());
			dto.setMemberLastNameValid(true);
		} else {
			isRowValid = false;
			dto.setMemberLastNameValid(false);
		}

		Cell nameToAppearOnInvoiceCell = cells.get(3);
		if (nameToAppearOnInvoiceCell != null) {
			nameToAppearOnInvoiceCell.setCellType(Cell.CELL_TYPE_STRING);
			dto.setNameToAppearOnInvoice(nameToAppearOnInvoiceCell.getStringCellValue().trim());
			dto.setNameToAppearOnInvoiceValid(true);
		} else {
			isRowValid = false;
			dto.setNameToAppearOnInvoiceValid(false);
		}


		Cell memberAddressCell = cells.get(4);
		if (memberAddressCell != null) {
			memberAddressCell.setCellType(Cell.CELL_TYPE_STRING);
			dto.setMemberAddress(memberAddressCell.getStringCellValue().trim());
			dto.setMemberAddressValid(true);
		} else {
			isRowValid = false;
			dto.setMemberAddressValid(false);
		}


		Cell phoneNumberCell = cells.get(5);
		if (phoneNumberCell != null) {
			phoneNumberCell.setCellType(Cell.CELL_TYPE_STRING);
			dto.setPhoneNumber(phoneNumberCell.getStringCellValue().trim());
			dto.setPhoneNumberValid(true);
		} else {
			isRowValid = false;
			dto.setPhoneNumberValid(false);
		}


		Cell emailCell = cells.get(6);
		if (emailCell != null) {
			emailCell.setCellType(Cell.CELL_TYPE_STRING);
			dto.setEmail(emailCell.getStringCellValue().trim());
			dto.setEmailValid(true);
		} else {
			dto.setEmail("NA");
			isRowValid = true; //this is to make the uploads pass when an email is not specified as specified by OTUNBA, as some consumers won't have emails
			dto.setEmailValid(true);
		}


		Cell billStartDateCell = cells.get(7);
		if (billStartDateCell != null) {

			if (billStartDateCell.getCellType() == CELL_TYPE_NUMERIC) {
				LOGGER.debug("billStartDateCell.getCellType() == HSSFCell.CELL_TYPE_NUMERIC");
				if (HSSFDateUtil.isCellDateFormatted(billStartDateCell)) {
//					System.out.println ("Row No.: " + row.getRowNum ()+ " " +row.getCell(0).getDateCellValue());
					dto.setBillStartDate2(billStartDateCell.getDateCellValue());
				}
			}

			billStartDateCell.setCellType(Cell.CELL_TYPE_STRING);
			dto.setBillStartDate(billStartDateCell.getStringCellValue().trim());
//			dto.setBillStartDate(billStartDateCell.getDateCellValue().toString());
			dto.setBillStartDateValid(true);
		} else {
			isRowValid = false;
			dto.setBillStartDateValid(false);
		}


		Cell billDueDateCell = cells.get(8);

		if (billDueDateCell != null) {
			billDueDateCell.setCellType(Cell.CELL_TYPE_STRING);
			dto.setBillDueDate(billDueDateCell.getStringCellValue().trim());
			dto.setBillEndDate(billDueDateCell.getStringCellValue().trim());
//			dto.setBillDueDate(billDueDateCell.getDateCellValue().toString());
			dto.setBillDueDateValid(true);
			dto.setBillEndDateValid(true);
		} else {
			isRowValid = false;
			dto.setBillDueDateValid(false);
			dto.setBillEndDateValid(false);
		}

		if (isRowValid) {
			failureReason = "NA";
		} else {
			if (failureReason.equalsIgnoreCase(""))
				failureReason = "Cell Empty";
		}
		validator = UploadedFileRowDto.UploadedFileRowValidator.builder()
				.rowValid(isRowValid)
				.failureReason(failureReason)
				.build();
		dto.setUploadedFileRowValidator(validator);
		dto.setExtraInvoiceData(extraInvoiceDataMap);
		loggerUtil.logData(dto);
		return dto;
	}

	@Override
	public File downloadBillTemplate(Bill bill) throws IOException {

		if (bill == null) {
			throw new IllegalArgumentException("Please specify a valid bill as bill cannot be null");
		}

		SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy hh-mm-ss a");
		Date dateGenerated = new Date();
		final String dateGeneratedAsString = sdf.format(dateGenerated);

		//this is the generated name for the workbook....
		String workBookName = bill.getName() + " bill template " + dateGeneratedAsString;
		workBookName = workBookName.replaceAll(" ", "_");
		String sheetName = bill.getName();

		//check if bill is not dynamic and exit quickly
		LOGGER.debug("about to//check if bill is not dynamic and exit quickly");
		if (!bill.getBillType().getId().equalsIgnoreCase(AppConstant.BillType.DYNAMIC)) {
			LOGGER.debug("done//check if bill is not dynamic and exit quickly");
			return createBillTemplate(false, 0, workBookName, sheetName, getStaticColumnHeaders());
		}

		//get the names of the bill items for this bill
		LOGGER.debug("about to get the names of the line items for this bill");
		final Object[] billItemNamesForBillArr = xBillService.findBillItemNamesForBill(bill.getId());

		LOGGER.debug("bill item names are {} ",billItemNamesForBillArr );

		final List<Object> billItemNamesForBillList = Arrays.asList(billItemNamesForBillArr);

		LOGGER.debug("item names for list are {} ", billItemNamesForBillList);
		final List<String> dynamicBillColumnHeaders = billItemNamesForBillList.parallelStream()
				.map(o -> o.toString() + " - Amount").collect(Collectors.toList());

		LOGGER.debug("building final columns");

		List<String> listFinalColumnHeaders = new ArrayList<>();

		listFinalColumnHeaders.addAll(getStaticColumnHeaders());
		listFinalColumnHeaders.addAll(dynamicBillColumnHeaders);

		LOGGER.debug("final column headers for excel with size {}", listFinalColumnHeaders.size());
//		loggerUtil.logData(listFinalColumnHeaders);

		return createBillTemplate(true, billItemNamesForBillArr.length,
				workBookName, sheetName, listFinalColumnHeaders);
	}

	private File createBillTemplate(boolean billIsDynamic, int dynamicBillLineItemCount,
	                                String workBookName, String sheetName, List<String> columnHeaders)
			throws IOException {

		Workbook workBook = new HSSFWorkbook();  // or new XSSFWorkbook();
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

		Sheet sheet = workBook.createSheet(sheetName);

		// Create first rowHeader. Rows are 0 based.
		Row rowHeader = sheet.createRow((short) 0);
		Row rowDummyColumn = sheet.createRow((short) 1);
		// Create a new font and alter it.
		Font font = workBook.createFont();
		font.setFontHeightInPoints((short) 11);
		font.setFontName("Calibri (Body)");//Arial
		font.setBold(true);
		font.setColor(HSSFColor.BLACK.index);

		// Fonts are set into a headerStyle so create a new one to use.
		CellStyle headerStyle = workBook.createCellStyle();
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

		for (int i = 0; i < columnHeaders.size(); i++) {
			final Cell cellA1 = rowDummyColumn.createCell(i);
			//LOGGER.debug("current i is {}", i);

			/*if(columnHeaders.get(i).equalsIgnoreCase(BILL_START_DATE)
					|| columnHeaders.get(i).equalsIgnoreCase(BILL_DUE_DATE)){
				DataFormat fmt = workBook.createDataFormat();
				headerStyle = workBook.createCellStyle();
				headerStyle.setDataFormat(fmt.getFormat("dd/mm/yyyy"));
				sheet.setDefaultColumnStyle(i, headerStyle);
				//cellA1.setCellStyle(headerStyle);
			}
			if (columnHeaders.get(i).equalsIgnoreCase(MEMBER_PHONE_NUMBER)) {
				DataFormat fmt = workBook.createDataFormat();
				headerStyle = workBook.createCellStyle();
				headerStyle.setDataFormat(fmt.getFormat("@"));
				sheet.setDefaultColumnStyle(i, headerStyle);
			}*/

			DataFormat fmt = workBook.createDataFormat();
			headerStyle = workBook.createCellStyle();
			headerStyle.setDataFormat(fmt.getFormat("@"));
			sheet.setDefaultColumnStyle(i, headerStyle);

			cellA1.setCellValue(getDummyFileRowData(billIsDynamic, dynamicBillLineItemCount).get(i));
		}

		String path = excelFileDownloadPath + workBookName + AppConstant.ExcelExtension.EXCEL_EXT_XLS;
		LOGGER.debug("the path \n{}",path);

		final File finalFile = new File(path);
		FileOutputStream fileOut = new FileOutputStream(finalFile);
		//FileOutputStream fileOut = new FileOutputStream(workBookName + AppConstant.ExcelExtension.EXCEL_EXT_XLS);
		workBook.write(fileOut);
		fileOut.close();


		return finalFile;

	}

	List<String> getDummyFileRowData(boolean isDynamic, int dynamicBillLineItemCount) {
		//Member Registration Number	Member First Name	Member Last Name	Name to appear on Invoice
		// Member Address	MSISDN/Member Phone Number	Member Email
		// Bill start date (dd/MM/YYYY)	Bill due date (dd/MM/YYYY)	Clem - Amount

		List<String> dummyFileHeaderWithStatic
				= Arrays.asList("NUMBER",
				"Test", "Test Surname",
				"Test Sur",
				"Lekki, Lagos",
				"+000000000000",
				"test.surname@cwg-plc.com",
				"28/10/2016",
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

		loggerUtil.logData(dynamicList);
		return dynamicList;

	}

	/*private static List<UploadedFileRowDto> convertExcelToObject(Vector dataHolder) {

		List<UploadedFileRowDto> uploadedFileRowDtos = new ArrayList<>();

		for (int i = 0; i < dataHolder.size(); i++) {//i=rowNum
			Vector cellStoreVector = (Vector) dataHolder.elementAt(i);

			UploadedFileRowDto dto = UploadedFileRowDto.builder().build();
			if (i > 0)
				for (int j = 0; j < cellStoreVector.size(); j++) {
					HSSFCell myCell = (HSSFCell) cellStoreVector.elementAt(j);
					String stringCellValue = myCell.toString();
					if (j == 0) {
						dto.setMemberRegistrationNumber(stringCellValue.trim());
					}
					if (j == 1) {
						dto.setMemberFirstName(stringCellValue.trim());
					}
					if (j == 2) {
						dto.setMemberLastName(stringCellValue.trim());
					}
					if (j == 3) {
						dto.setNameToAppearOnInvoice(stringCellValue.trim());
					}
					if (j == 4) {
						dto.setMemberAddress(stringCellValue.trim());
					}
					if (j == 5) {
						dto.setPhoneNumber(stringCellValue.trim());
					}
					if (j == 6) {
						dto.setEmail(stringCellValue.trim());
					}
					if (j == 7) {
						dto.setBillStartDate(stringCellValue.trim());
					}
					if (j == 8) {
						dto.setBillDueDate(stringCellValue.trim());
					}
//				if (j == 9) {
//					dto.setBillEndDate(stringCellValue.trim());
//				}
					dto.setUploadedFileRowValidator(new UploadedFileRowDto.UploadedFileRowValidator(true, ""));
					//System.out.print(stringCellValue + " -i " + i + ", +j " + j + "\t");
				}
			System.out.println(dto);
			if (dto.getPhoneNumber() != null) {
				if (dto.getPhoneNumber().length() < 20) {
					uploadedFileRowDtos.add(dto);
				}
			}
		}
		return uploadedFileRowDtos;
	}*/

	/**
	 * i upload
	 * validate the upload
	 * return and tell the guy its ok to go
	 */
//	@Override
//	public UploadedBillTemplateDto uploadBillTemplateWWWW(Bill bill, InputStream fileInputStream) throws IOException {
//
///*		FileInputStream file
////				= new FileInputStream("/usr/local/_development/_workspaces/eclipse_workspace/bills-and-pay/workBookNameBnP.xls");
//				= new FileInputStream(fileNameWithFilePath);*/
//
//		Workbook workbook = new HSSFWorkbook(fileInputStream);
//
//		//Get first/desired sheet from the workbook
//		Sheet sheet = workbook.getSheetAt(0);
//
//		//** We now need something to iterate through the cells.**/
//		Iterator rowIter = sheet.rowIterator();
//
//
//		Vector cellVectorHolder = new Vector();
//		while (rowIter.hasNext()) {
//			HSSFRow myRow = (HSSFRow) rowIter.next();
//			Iterator cellIter = myRow.cellIterator();
//			Vector cellStoreVector = new Vector();
//			while (cellIter.hasNext()) {
//				HSSFCell myCell = (HSSFCell) cellIter.next();
//				cellStoreVector.addElement(myCell);
//			}
//			cellVectorHolder.addElement(cellStoreVector);
//		}
//
//		/**
//		 * TODO do sth with this
//		 */
//		final List<UploadedFileRowDto> uploadedFileRowDtos = convertExcelToObject(cellVectorHolder);
//
//		UploadedBillTemplateDto templateDto =
//				UploadedBillTemplateDto.builder()
//						.bill(bill)
//						.uploadedFileRowDtos(uploadedFileRowDtos)
//						.build();
//
//		final List<UploadedFileRowDto> billTransactions = xBillTransactionService.uploadBillTransactions(templateDto);
//
//		templateDto.setUploadedFileRowDtos(billTransactions);
//
//		return templateDto;
//
//	}

}
