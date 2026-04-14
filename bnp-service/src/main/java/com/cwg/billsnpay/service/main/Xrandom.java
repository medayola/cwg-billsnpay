//package com.cwg.billsnpay.service.main;
//
//import com.cwg.billsnpay.dto.service.UploadedFileRowDto;
//import org.apache.poi.hssf.usermodel.HSSFCell;
//import org.apache.poi.hssf.usermodel.HSSFRow;
//import org.apache.poi.hssf.usermodel.HSSFWorkbook;
//import org.apache.poi.hssf.util.HSSFColor;
//import org.apache.poi.ss.usermodel.*;
//
//import java.io.FileInputStream;
//import java.io.FileOutputStream;
//import java.io.IOException;
//import java.util.*;
//
///**
// * @author : Clement Nosariemen Ojo
// * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
// * @date ::: November 21, 2016  6:13 PM
// * -------------------------------------------------------------
// * PLEASE DO NOT TOUCH
// * <p>
// * http://poi.apache.org/spreadsheet/quick-guide.html#NewWorkbook
// */
//public class Xrandom {
//
//	private static final String BILL_START_DATE = "Bill start date";
//	private static final String BILL_END_DATE = "Bill end date";
//	private static final String BILL_DUE_DATE = "Bill due date";
//
//	public static void main(String[] args) throws IOException {
//		Xrandom xrandom = new Xrandom();
//		//xrandom.createBillTemplate();
//
//		final List<String> strings = Arrays.asList(
//				"Member registration number",
//				"Member first name",
//				"Member last name",
//				"Name to appear on invoice",
//				"Member address",
//				"MSISDN/Member phone number",
//				"Member email",
//				BILL_START_DATE,
//				BILL_DUE_DATE,
//				BILL_END_DATE
//		);
//
//		//xrandom.createBillTemplatex("sheetName-tada", strings, "workBookName");
//
//		xrandom.xxR();
//	}
//
//	private static void convertExcelToObject(Vector dataHolder) {
//
//		for (int i = 0; i < dataHolder.size(); i++) {//i=rowNum
//			Vector cellStoreVector = (Vector) dataHolder.elementAt(i);
//
//			UploadedFileRowDto dto = UploadedFileRowDto.builder().build();
//
//			for (int j = 0; j < cellStoreVector.size(); j++) {
//				HSSFCell myCell = (HSSFCell) cellStoreVector.elementAt(j);
//				String stringCellValue = myCell.toString();
//				if (j == 0) {
//					dto.setMemberRegistrationNumber(stringCellValue);
//				}
//				if (j == 1) {
//					dto.setMemberFirstName(stringCellValue);
//				}
//				if (j == 2) {
//					dto.setMemberLastName(stringCellValue);
//				}
//				if (j == 3) {
//					dto.setNameToAppearOnInvoice(stringCellValue);
//				}
//				if (j == 4) {
//					dto.setMemberAddress(stringCellValue);
//				}
//				if (j == 5) {
//					dto.setPhoneNumber(stringCellValue);
//				}
//				if (j == 6) {
//					dto.setEmail(stringCellValue);
//				}
//				if (j == 7) {
//					dto.setBillStartDate(stringCellValue);
//				}
//				if (j == 8) {
//					dto.setBillDueDate(stringCellValue);
//				}
//				if (j == 9) {
//					dto.setBillEndDate(stringCellValue);
//				}
//				dto.setUploadedFileRowValidator(new UploadedFileRowDto.UploadedFileRowValidator(true,""));
//				//System.out.print(stringCellValue + " -i " + i + ", +j " + j + "\t");
//			}
//			System.out.println(dto);
//		}
//	}
//
//
//	void xxR() throws IOException {
//		//Create Workbook instance holding reference to .xlsx file
//
////		FileInputStream file = new FileInputStream(new File("workBookName.xlsx"));
//
//		FileInputStream file
////				= new FileInputStream("/usr/local/_development/_workspaces/eclipse_workspace/bills-and-pay/workBookNameBnP.xls");
//				= new FileInputStream("/Users/clement/Downloads/CIPM2.xls");
//
//		Workbook workbook = new HSSFWorkbook(file);
//
//		//Get first/desired sheet from the workbook
//		Sheet sheet = workbook.getSheetAt(0);
//
//		//** We now need something to iterate through the cells.**/
//		Iterator rowIter = sheet.rowIterator();
//
//		Vector cellVectorHolder = new Vector();
//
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
//		convertExcelToObject(cellVectorHolder);
//
//		System.exit(1);
//
//
////		for (Row row : sheet) {
////			for (int rowIndex = 0; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
////				row = sheet.getRow(rowIndex);
////				if (row != null) {
////					String cellValueMay = null;
////					for (int colIndex = 0; colIndex < row.getPhysicalNumberOfCells(); colIndex++) {
////
////						if (colIndex == 1) {
////							final Cell cell = row.getCell(colIndex);
////							if (cell != null) {
////								// Found column and there is value in the cell.
////								final String stringCellValue = cell.getStringCellValue();
////								System.err.println("stringCellValue +" + stringCellValue);
////								break;
////							}
////						}
////
////						// Do something with the cellValueMaybeNull here ...
////					}
////				}
////			}
////		}
////
////
////		int i = 1;
////		for (Row row : sheet) { // For each Row.
////
//////			Cell cell = row.getCell(0); // Get the Cell at the Index / Colum you want.
//////			System.err.println("vvv - " + cell.getStringCellValue());
////			if (row.getRowNum() > 0) {
////				Cell cell = row.getCell(i);
////
////				String vv = "";
////				switch (cell.getCellType()) {
////					case Cell.CELL_TYPE_NUMERIC:
////						vv = cell.getNumericCellValue() + "";
////						break;
////					case Cell.CELL_TYPE_STRING:
////						vv = cell.getStringCellValue();
////						break;
////				}
////				System.err.println("vvv - " + vv);
////			}
////			i++;
////		}
////
////		//Iterate through each rows one by one
////		Iterator<Row> rowIterator = sheet.iterator();
////
////		List<UploadedFileRowDto> rowDtos = new ArrayList<>();
////
////		while (rowIterator.hasNext()) {
////			Row row = rowIterator.next();
////			//For each row, iterate through all the columns
////			Iterator<Cell> cellIterator = row.cellIterator();
////
////			System.out.println();
////			while (cellIterator.hasNext()) {
////				Cell cell = cellIterator.next();
////
//////				if (row.getRowNum() > 0) { //To filter column headings
//////					if (cell.getColumnIndex() == columnIndex) {// To match column index
//////						switch (cell.getCellType()) {
//////							case Cell.CELL_TYPE_NUMERIC:
//////								columndata.add(cell.getNumericCellValue() + "");
//////								break;
//////							case Cell.CELL_TYPE_STRING:
//////								columndata.add(cell.getStringCellValue());
//////								break;
//////						}
//////					}
//////				}
////
////				System.err.println("xxx \t " + cell);
////			}
////
////			System.out.println("row end");
////		}
////
//////		while (rowIterator.hasNext()) {
//////			Row row = rowIterator.next();
//////			//For each row, iterate through all the columns
//////			Iterator<Cell> cellIterator = row.cellIterator();
//////
//////			while (cellIterator.hasNext()) {
//////				Cell cell = cellIterator.next();
//////
//////				System.err.println("xxx \t " + cell);
////////				System.err.println();
//////
//////
//////				//Check the cell type and format accordingly
////////				switch (cell.getCellType()) {
////////
////////
////////					case Cell.CELL_TYPE_NUMERIC:
////////
////////						System.out.print("xxx- " + cell.getNumericCellValue() + "\t");
////////
//////////						dto.setMemberRegistrationNumber(cell.getNumericCellValue());
//////////						dto.setMemberName(cell.getStringCellValue());
//////////						dto.setMemberAddress(cell.getStringCellValue());
//////////						dto.setPhoneNumber(cell.getStringCellValue());
//////////						dto.setEmail(cell.getStringCellValue());
//////////						dto.setBillType(cell.getStringCellValue());
//////////						dto.setBillStartDate(cell.getStringCellValue());
//////////						dto.setBillDueDate(cell.getStringCellValue());
//////////						dto.setBillEndDate(cell.getStringCellValue());
////////						break;
////////
////////					case Cell.CELL_TYPE_STRING:
////////						System.out.print("yyy- " + cell.getStringCellValue() + "\t");
////////
////////						UploadedFileRowDto dto = new UploadedFileRowDto();
////////
////////						dto.setMemberRegistrationNumber(cell.getStringCellValue());
////////						dto.setMemberName(cell.getStringCellValue());
////////						dto.setMemberAddress(cell.getStringCellValue());
////////						dto.setPhoneNumber(cell.getStringCellValue());
////////						dto.setEmail(cell.getStringCellValue());
////////						dto.setBillType(cell.getStringCellValue());
////////						dto.setBillStartDate(cell.getStringCellValue());
////////						dto.setBillDueDate(cell.getStringCellValue());
////////						dto.setBillEndDate(cell.getStringCellValue());
////////						rowDtos.add(dto);
////////						break;
////////
////////				}
//////
//////
//////			}
//////			System.out.println("");
//////			System.out.println("");
//////			System.err.println(rowDtos);
//////		}
//		file.close();
//	}
//
//	/**
//	 * i upload
//	 * validate the upload
//	 * return and tell the guy its ok to go
//	 * <p>
//	 * async - send to queue
//	 *
//	 * @param sheetName
//	 * @param strings
//	 * @param workBookName
//	 * @throws IOException
//	 */
//
//	public void createBillTemplatex(String sheetName, List<String> strings, String workBookName) throws IOException {
//		Workbook wb = new HSSFWorkbook();  // or new XSSFWorkbook();
//		CreationHelper createHelper = wb.getCreationHelper();
//
//		Sheet sheet = wb.createSheet(sheetName);
//		Row row = sheet.createRow((short) 0);
//		// Create a new font and alter it.
//		Font font = wb.createFont();
//		font.setFontHeightInPoints((short) 10);
//		font.setFontName("Arial");
//		font.setBold(true);
//		font.setColor(HSSFColor.BLACK.index);
//
//		// Fonts are set into a style so create a new one to use.
//		CellStyle style = wb.createCellStyle();
//		style.setFont(font);
//
//		for (int i = 0; i < strings.size(); i++) {
//
//			final Cell cellA2 = row.createCell(i);
//			cellA2.setCellValue(strings.get(i));
//			style.setDataFormat(createHelper.createDataFormat().getFormat("dd/mm/yyyy"));
//			cellA2.setCellStyle(style);
//			if (strings.get(i).equalsIgnoreCase(BILL_START_DATE)) {
//				cellA2.setCellValue(BILL_START_DATE);
//			}
//			if (strings.get(i).equalsIgnoreCase(BILL_DUE_DATE)) {
//				cellA2.setCellValue(BILL_END_DATE);
//			}
//			if (strings.get(i).equalsIgnoreCase(BILL_END_DATE)) {
//				cellA2.setCellValue(BILL_END_DATE);
//			}
//
//			if (!strings.get(i).equalsIgnoreCase(BILL_START_DATE) && !strings.get(i).equalsIgnoreCase(BILL_END_DATE)) {
//				final Cell cellA1 = row.createCell(i);
//				cellA1.setCellValue(strings.get(i));
//				cellA1.setCellStyle(style);
//			}
//
//		}
//
//		FileOutputStream fileOut = new FileOutputStream(workBookName + ".xls");
//		wb.write(fileOut);
//		fileOut.close();
//	}
//
//	public void createBillTemplate() throws IOException {
//
//		Workbook wb = new HSSFWorkbook();  // or new XSSFWorkbook();
//		CreationHelper createHelper = wb.getCreationHelper();
//
//		Sheet sheet = wb.createSheet("Bill template name");
//
//
//		// Create a row and put some cells in it. Rows are 0 based.
//		Row row = sheet.createRow((short) 0);
//
//
//		// Create a new font and alter it.
//		Font font = wb.createFont();
//		font.setFontHeightInPoints((short) 10);
////		font.setFontName("Courier New");
//		font.setFontName("Arial");
//		font.setBold(true);
////		font.setItalic(true);
////		font.setStrikeout(true);
//
//		//HSSFFont font = wb.createFont();
////		font.setColor(HSSFColor.RED.index);
//		font.setColor(HSSFColor.BLACK.index);
//		//style.setFont(font);
//
//		// Fonts are set into a style so create a new one to use.
//		CellStyle style = wb.createCellStyle();
//		style.setFont(font);
//
//
//		// Create a cell and put a value in it.
//		//Cell cell = row.createCell(0);
//		//cell.setCellValue(1);
//		final Cell cellA1 = row.createCell(0);
//		cellA1.setCellValue("FIRST NAME");
//		cellA1.setCellStyle(style);
//		final Cell cellB1 = row.createCell(1);
//		cellB1.setCellValue("LAST NAME");
//		cellB1.setCellStyle(style);
//		final Cell cellC1 = row.createCell(2);
//		cellC1.setCellValue("EMAIL");
//		cellC1.setCellStyle(style);
//		final Cell cellD1 = row.createCell(3);
//		cellD1.setCellValue("PHONE NUMBER");
//		cellD1.setCellStyle(style);
//		final Cell cellE1 = row.createCell(4);
//		cellE1.setCellValue("NAME TO APPEAR ON INVOICE");
//		cellE1.setCellStyle(style);
////		final Cell cell1 = row.createCell(0);cell1.setCellValue("First Name");cell1.setCellStyle(style);
//
////		row.createCell(1).setCellValue(1);
////		row.createCell(2).setCellValue(createHelper.createRichTextString("This is a string"));
////		row.createCell(3).setCellValue(true);
////		row.createCell(4).setCellValue(new Date());
//
//
//		CellStyle cellStyle = wb.createCellStyle();
//		cellStyle.setDataFormat(createHelper.createDataFormat().getFormat("m/d/yy h:mm"));
//
//		Cell cell;
//
////		/you can also set date as java.util.Calendar
//		cell = row.createCell(5);
//		cell.setCellValue(Calendar.getInstance());
//		cell.setCellStyle(cellStyle);
//
//
//		FileOutputStream fileOut = new FileOutputStream("workbook.xls");
//		wb.write(fileOut);
//		fileOut.close();
//
//
//	}
//
//
//}
//
////@Data
////class UploadedFileRowDto implements Serializable{
////
////	private static final long serialVersionUID = -5942385663779226831L;
////
////	private String memberRegistrationNumber;
////	private String memberFirstName;
////	private String memberLastName;
////	private String nameToAppearOnInvoice;
////	private String memberAddress;
////	private String phoneNumber;
////	private String email;
////	private String billStartDate;
////	private String billDueDate;
////	private String billEndDate;
////
////	private UploadedFileRowValidator uploadedFileRowValidator;
////
////
////
////}
////@Data
////@AllArgsConstructor
////class UploadedFileRowValidator implements Serializable{
////
////	private static final long serialVersionUID = 186310648156313964L;
////	private boolean rowValid;
////	private String failureReason;
////
////}