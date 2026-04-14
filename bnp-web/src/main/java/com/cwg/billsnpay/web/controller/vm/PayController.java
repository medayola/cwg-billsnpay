/*
package com.cwg.billsnpay.web.controller.vm;

import com.cwg.billsnpay.domain.*;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.domain.xtras.EncDec;
import com.cwg.billsnpay.dto.domain.PaymentDto;
import com.cwg.billsnpay.dto.domain.SwitchBillPaymentDto;
import com.cwg.billsnpay.dto.service.CustomBillDtoWrapper;
import com.cwg.billsnpay.dto.service.CustomBillItemDto;
import com.cwg.billsnpay.dto.service.PaymentReceiptDto;
import com.cwg.billsnpay.service.gen.BillTransactionService;
import com.cwg.billsnpay.service.gen.ChargeService;
import com.cwg.billsnpay.service.main.XBillTransactionService;
import com.cwg.billsnpay.service.main.XDocumentGeneratorService;
import com.cwg.billsnpay.service.main.XPaymentService;
import com.cwg.billsnpay.web.controller.AbstractBaseBackingBean;
import com.cwg.billsnpay.web.retrofit.client.dto.InterSwitchGetTranStatusResponse;
import com.cwg.billsnpay.web.retrofit.client.InterswitchService;
import com.cwg.billsnpay.web.util.*;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.servlet.http.HttpServletResponse;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.*;

*/
/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 20, 2016  12:51 PM
 * -------------------------------------------------------------
 *//*

@Data
@Component
@Scope("view")
public class PayController extends AbstractBaseBackingBean implements Serializable {

	private static final long serialVersionUID = -2258540623587133630L;

	private static Logger LOGGER = LoggerFactory.getLogger(PayController.class);

	// This will be replaced by the actual api call
	@Inject private XPaymentService xPaymentService;
	@Inject private PaymentProcessorPayLoadBuilder processorPayLoadBuilder;
	@Inject private QueryStringBuilderService queryStringBuilderService;
	@Inject private ChargeService chargeService;
	@Inject private EncDecService encDecService;
	@Inject private XDocumentGeneratorService xDocumentGeneratorService;


	@Inject private XBillTransactionService xBillTransactionService;

	@Getter@Setter private Charge convenienceCharge;

	@Inject private InterswitchService interswitchService;

	@Value("${interswitch.product.code}")
	private String interswitchProductCode;

	@Value("${nibss.product.code}")
	private String nibssProductCode;

	@Value("${interswitch.interswitch.mac.key}")
	private String interswitchMacKey;


	@Inject
	private Gson gson;

	@Value("${receipt.file.download.path}")
	String receiptFileDownloadPath;

	@Value("${biller.image.file.path}")
	String billerImageFilePath;


	private BillTransaction billTransaction;
	private CustomBillDtoWrapper customBillDtoWrapper;
	private PaymentReceiptDto paymentReceiptDto;
	private String pdfFileName;

	private String billRef;
	private PayViaQTellerVm payViaQTellerVm;
	private QuickTellerResponseDto quickTellerResponseDto;
	private String processorName;

	@Inject
	private BillTransactionService billTransactionService;
	private String paymentProcessorUrl;
	private String callBackUrl;
	private List<CustomPaymentMethodDto> customPaymentMethodDtoList;
	private CustomPaymentMethodDto selectedCustomPaymentMethodDto;
	private String paymentProcessorEndpointUrl;
	private List<FormField> formFields;
	private BigDecimal grandTotal;
	private String customerName;
	private String amount;
	private CustomPaymentMethodDto customPaymentMethodDto;
	private BigDecimal processingFee;

	public void setSelectedCustomPaymentDto(CustomPaymentMethodDto customPaymentMethodDto){

		processingFee = new BigDecimal(0);
		LOGGER.debug("setSelectedCustomPaymentDto called");
		this.customPaymentMethodDto = customPaymentMethodDto;

		LOGGER.debug("finished setting the selected custom payment dto");

		if(billTransaction.getBill().getProcessingFeeBurdenBearerType()
				.getId().equals(AppConstant.ProcessingFeeBurdenBearerType.CONSUMER)){

			LOGGER.debug("burden type chosen is the consumer, calculating the necessary charges");

			try{
				processingFee =
						xPaymentService.getProcessingFeeOffset(customPaymentMethodDto.getId(), billTransaction.getAmountPayable() );

			}catch (Exception e){
				LOGGER.error("failed calculating fee check set up for payment method with id {} ",
						customPaymentMethodDto.getId());
			}


			LOGGER.debug("processing fee is {} ", processingFee);

			grandTotal = grandTotal.add(processingFee);
			LOGGER.debug("new grand total is {} ", grandTotal);
		}





		LOGGER.debug("calculate the payment charge based on the settings of consumer bill");
	}

	public String onSubmitPayViaQuickTeller() {
		LOGGER.debug("passed in payment dto {} ", customPaymentMethodDto);
		selectedCustomPaymentMethodDto = customPaymentMethodDto;
		LOGGER.debug("Selected Payment Processor {} ", selectedCustomPaymentMethodDto.getName());

		// Generate the transaction ID
		String trans_id = getTranRef();
		String transName = selectedCustomPaymentMethodDto.getSwitchTransactionResponseFieldName();

		BigDecimal amount = grandTotal;

		LOGGER.debug("total amount is {}, the charge {} ", billTransaction.getAmountPayable(), convenienceCharge.getAmount());

		String paymentProcName = selectedCustomPaymentMethodDto.getName();
		String selectedProcessorProductCode = ("interswitchProductCode".toLowerCase()
				.indexOf(paymentProcName.toLowerCase()) != -1)
				?interswitchProductCode:
				("nibssProductCode".toLowerCase().
						indexOf(paymentProcName.toLowerCase()) != -1)
						?nibssProductCode:
						null;

		LOGGER.debug("Selected Product Code {} ", selectedProcessorProductCode);

		if(selectedProcessorProductCode == null) {
			addErrorMessage("The Selected Payment Method Processor is current unavailable to process your payment!");
			return "";
		}



		// Build the AbstractPayLoad
		AbstractPayloadDto abstractPayloadDto = AbstractPayloadDto.builder()
				.transactionId(trans_id)
				.productId(selectedProcessorProductCode) //6204
				.paymentProcessorType(selectedCustomPaymentMethodDto.getName())
				.payerEmail(billTransaction.getAppUser().getEmail()) // Will get this from the consumer details
				.payerName(billTransaction.getAppUser().getAppUserDetail().getFirstName() + " " +
						billTransaction.getAppUser().getAppUserDetail().getFirstName()) // Will get this from the consumer details
				.payerPhone(billTransaction.getAppUser().getAppUserDetail().getPhoneNumber()) // Will get this from the consumer details
				.paymentType(billTransaction.getBill().getName()) // Would get this from the Bill Name
				.amount(grandTotal)
				.currencyCode("566")
				.callbackURL(selectedCustomPaymentMethodDto.getCallBackUrl()
						+"?tn="+ EncDec.INSTANCE.encryptAndEncode(transName+":"+amount))
				.build();

		LOGGER.debug("payload generated {} " , abstractPayloadDto);
		// Build the complete payload here
		formFields = processorPayLoadBuilder
				.buildFormFieldPayLoad(abstractPayloadDto);

		// Build a mapping of the processor url and formfields
		Map<String, List<FormField>> urlAndFieldsMap = new HashMap<>();
		urlAndFieldsMap.put(selectedCustomPaymentMethodDto.getPaymentProcessorUrl(),
				formFields);
		addToSession("formField", urlAndFieldsMap);

		//Create and store the Switch Selected and some neccessary details
		SwitchBillPaymentDto switchBillPaymentDto = SwitchBillPaymentDto.builder()
				.billTransactionRef(getBillRef()) // This will be gotten from the Bill Reference passed
				.paymentMethodId(selectedCustomPaymentMethodDto.getId())
				.requestSwitch(selectedCustomPaymentMethodDto.getName())
				.switchTransactionId(trans_id)
				.build();

		// Save the SwitchBillPayment - I'm coming back
		xPaymentService.saveSwitchBillPaymentTransaction(switchBillPaymentDto, currentUser());

		return PAYMENT_PROCESSOR;
	}

	*/
/**
	 * validate if the billref is ok otherwise throw him back
	 *//*

	public void validateBillReferenceViewAction(){
		LOGGER.info("billRef {}", billRef);
		Gson gson = new Gson();

		if(billRef == null){

			redirect("/");
		}else{


			Optional<BillTransaction> billTransactionOptional =
					billTransactionService.getRepository().findBillTransactionByBillReference(billRef);


			if(billTransactionOptional.isPresent()){

				billTransaction = billTransactionOptional.get();
				LOGGER.debug("finding bill transaction by it {}",billTransaction.getId());
				Optional<CustomBillDtoWrapper> customBillDtoWrapperOptional = xBillTransactionService
						.findBillTransactionBreakdown(billTransaction.getId());

				if(customBillDtoWrapperOptional.isPresent())
					customBillDtoWrapper = customBillDtoWrapperOptional.get();

				LOGGER.debug("getting the cwg charge for the transaction");
				convenienceCharge = xBillTransactionService.getConvinienceCharge();
				grandTotal = convenienceCharge.getAmount().add(billTransaction.getAmountPayable());
			}else {

				LOGGER.error("invalid bill reference {} ", billRef);
				redirect("/");
			}



		}

		//http://stackoverflow.com/questions/17650419/unable-to-parse-json-array-using-gson
		// The following lines is simulating the exchange via API
		// Because of Type Casting problems, I converted the payment service response to
		// a JSON (toJson) and then converted it to the intended Object (fromJson)
		customPaymentMethodDtoList = gson.fromJson (
				gson.toJson(xPaymentService.getAllPaymentMethodWithFilePathRef().get()),
				new TypeToken<List<CustomPaymentMethodDto>>(){}.getType());

	}

	public void computeProcessorRequestForViewAction() {
		Map<String, List<FormField>> field =
				(Map<String, List<FormField>>)getFromSession("formField");

		for(String key : field.keySet()) {
			paymentProcessorUrl = key;
			formFields = (List<FormField>)field.get(key);
		}

		LOGGER.info("Payment ProcessorURL {}", paymentProcessorUrl);
		LOGGER.info("Payment FormField {}", formFields);
	}

	public void processResponseFromPaymentProcessor() {
		FacesContext facesContext = FacesContext.getCurrentInstance();
		Map<String, String> parameterMap = facesContext.getExternalContext().getRequestParameterMap();

		//internal transaction id sent out
		String switch_trans_id = parameterMap.get("tn"); //Get this from the switch response
		LOGGER.info("Retrieve the selected SwitchBillPayment {}", switch_trans_id);

		if(switch_trans_id == null){
			LOGGER.error("invalid application call");
			redirect("/");
			return;
		}

		LOGGER.debug("decoding transaction id");
		switch_trans_id = EncDec.INSTANCE.decodeAndDecrypt(switch_trans_id);

		LOGGER.info("Retrieve the selected SwitchBillPayment {}", switch_trans_id);
		// Retrieve the actual transaction id
		String[] retValue = switch_trans_id.split(":");

		if(retValue.length != 2){
			LOGGER.error("invalid application call, invalid reference decoded");
			redirect("/");
			return;
		}

		String trans_id = parameterMap.get(retValue[0]);// Get the transaction id

		LOGGER.info("Retrieve the selected Transaction ID {}", trans_id);
		// Retrieve the paid amount
		String amount_paid = retValue[1];


		//if any parameter is null redirect to home page
		if(amount_paid == null || trans_id == null){

			LOGGER.error("invalid transaction");
			redirect("/");
			return;
		}



		// Retrieve the selected SwitchBillPayment
		LOGGER.info("Retrieve the selected SwitchBillPayment {} amount {} ", trans_id, amount_paid);
		Optional<SwitchBillPaymentDto> switchBillPayment =
				xPaymentService.findSwitchBillPaymentByTransaction(trans_id);

		if(!switchBillPayment.isPresent()){
			LOGGER.error("transaction not found in  the system, thank u for trying to hack me");
			redirect("/");
			return;
		}

		String switchResponseParams = buildSwitchResponseJson(parameterMap);

		// update the SwitchBillDto Details
		SwitchBillPaymentDto switchBillPayment1 = switchBillPayment.get();

		switchBillPayment1.setSwitchResponse(switchResponseParams);

		//validate payment if it went through


	//	String validateTransactionUrl =


		String strippedAmount = amount_paid.replace(".","");

		LOGGER.debug("amount paid is {} ", strippedAmount);


		LOGGER.debug("about to validate interswitch call back");

		InterSwitchGetTranStatusResponse interSwitchGetTranStatusResponse =
							interswitchService
									.getInterswitchTranStatus(interswitchProductCode,
											switchBillPayment1.getSwitchTransactionId(),
											strippedAmount,
											MessageDigestGenerator
													.computeHash(interswitchProductCode+switchBillPayment1.getSwitchTransactionId()+interswitchMacKey));


		LOGGER.debug("check if the response was successfull");

		if(interSwitchGetTranStatusResponse.getResponseCode().equalsIgnoreCase("00")){

			switchBillPayment1.setTransactionStatus("SUCCESSFUL");

			xPaymentService.updateSwitchBillPaymentByTransaction(switchBillPayment1, currentUser());
			LOGGER.info("Finished Saving SwitchBillPayment updated {}", switchBillPayment.get());

			// Get the BillTransaction
			//Optional<BillTransaction> billTransaction = billTransactionService.
			Optional<BillTransaction> billTransaction = xBillTransactionService
					.findBillTransactionByRef(switchBillPayment.get().getBillTransactionRef());
			LOGGER.info("Fetched Switch TransRef {}", switchBillPayment.get().getBillTransactionRef());
			LOGGER.info("Fetched BillTransaction update {}", billTransaction.get().getId());

			//Build the Payment Details and Save the payment details
			PaymentDto paymentDto = PaymentDto.builder()
					.amountPaid(new BigDecimal(Double.parseDouble(amount_paid)))
					.appFilePathId("")
					.billTransactionId(billTransaction.get().getBillReference())
					.paymentDate(ZonedDateTime.now())
					.narration("Payment of "+amount_paid+" was paid") // Will be externalized
					.paymentMethodId(switchBillPayment.get().getPaymentMethodId())
					.paymentReference(switchBillPayment.get().getBillTransactionRef())
					.build();

			// Save the payment details
			xPaymentService.createPaymentRecordAndUpdateBillTransactionStatus(paymentDto, currentUser());

			LOGGER.debug("Payment Record created {}");
			for (Map.Entry<String, String> entry : parameterMap.entrySet()) {
				String key = entry.getKey();
				String value = entry.getValue().toString();
				// do stuff
				LOGGER.debug(" key -> {}, value -> {}", key, value);
			}

			Bill bill = billTransaction.get().getBill();
			Biller biller = bill.getBiller();


			String billerName = biller.getName();
			String billerContact = "";
			String billerLogo = biller.getAppFilePath().getFileName()+"."+biller.getAppFilePath().getFileType();

			List<BillItem> lineItems = new ArrayList<>();

		*/
/*if(bill.getBillType().getId().equals(AppConstant.BillType.STATIC)){

			LOGGER.debug("Entering the BillItem Query {}", bill.getId());
			Optional<List<BillItem>> billItemList = xBillTransactionService.getAllBillItemByBill(bill);

			lineItems = billItemList.get();

		}else if(bill.getBillType().getId().equals(AppConstant.BillType.DYNAMIC)){

			LOGGER.debug("dynamic bill items are {} " ,billTransaction.get().getDynamicBillItems() );
			 HashMap<String, Double> foundCustomList =
					 (HashMap<String, Double> )gson.fromJson(billTransaction.get().getDynamicBillItems(), HashMap.class);

			for(String key : foundCustomList.keySet()){
				lineItems.add(BillItem.builder().name(key)
						.amount(new BigDecimal(foundCustomList.get(key),
								MathContext.DECIMAL64)).build());
			}
		}*//*





			// Fetch the Bill Items for this bill
			//LOGGER.debug("Bill Item {}", lineItems.size());
			Map<String, Object> billItemsMap = new HashMap<>();




			Optional<CustomBillDtoWrapper> customBillDtoWrapperOptional =
					xBillTransactionService.findBillTransactionBreakdown(billTransaction.get().getId());


			for(CustomBillItemDto bi : customBillDtoWrapperOptional.get().getCustomBillDto().getCustomBillItemDtos())
				billItemsMap.put(bi.getName(),bi.getAmount().toString());



			Optional<List<Charge>> charge = chargeService.getRepository().findByHidden(true);

			String consumerEmail = billTransaction.get().getAppUser().getEmail();

			//try {
			*/
/*ServletContext ctx = (ServletContext) FacesContext.getCurrentInstance()
					.getExternalContext().getContext();
			String realPath = ctx.getRealPath("/");
			LOGGER.debug("Context Path: {}",realPath);*//*


				//String resourcesPath = realPath+"resources"+ File.separator;

				LOGGER.debug("**** receiptFileDownloadPath *****{}",receiptFileDownloadPath);

				LOGGER.debug("Build The payment receipt ");
				paymentReceiptDto = PaymentReceiptDto.builder()
						.customerName(billTransaction.get().getNameOnReciept())
						.billerContact(billerContact)
						//.billerLogo(resourcesPath+"img"+ File.separator+"biller"+File.separator+billerLogo)
						.billerLogo(billerImageFilePath+billerLogo)
						.billerName(billerName)
						.invoiceAmount(billTransaction.get().getAmountPayable().toString())
						.invoiceDate(paymentDto.getPaymentDate().toString())
						.invoiceNumber(switchBillPayment.get().getSwitchTransactionId())
						.convenienceFee(charge.get().get(0).getAmount().doubleValue())
						.convenienceDesc(charge.get().get(0).getName())
						.amountPaid(paymentDto.getAmountPaid().toString())
						.consumerEmail(consumerEmail)
						.lineItem(billItemsMap)
						.build();

				LOGGER.debug("sending to receipt");

				addToSession("receipt", paymentReceiptDto);


	*/
/*			pdfFileName = xDocumentGeneratorService.generatePdf(receiptFileDownloadPath
						,paymentReceiptDto);
				*//*


				redirect("/app/pay/payment-receipt.srf?transactionId="+billTransaction.get().getId());

		*/
/*	} catch (IOException e) {
				e.printStackTrace();
			} catch (DocumentException e) {
				e.printStackTrace();
			}*//*

			//generatePDF(paymentReceiptDto);


		}else{

			redirect("/app/failed.srf");

		}


	}


	private static String getTranRef() {
		Random random = new Random();
		String letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
		Integer n = 1000000 + random.nextInt(9999999);
		String tansValue = "";
		for(int i = 3; i > 0; --i) {
			tansValue += letters.charAt(random.nextInt(26));
		}
		tansValue += n.toString();
		LOGGER.debug(tansValue);
		return tansValue;
	}

	private String buildSwitchResponseJson(Map<String, String> params) {
		StringBuilder toJsonStr = new StringBuilder("{\n");
		String quote = "\"";

		for(Map.Entry<String, String> map : params.entrySet()) {
			toJsonStr
					.append(quote)
					.append(map.getKey())
					.append(quote)
					.append(":")
					.append(quote)
					.append(map.getValue())
					.append(quote)
					.append(",\n");
		}
		toJsonStr.append("}");

		return toJsonStr.toString();
	}

	public void generatePDF(PaymentReceiptDto paymentReceiptDto) {
		FacesContext facesContext = FacesContext.getCurrentInstance();
		ExternalContext externalContext = facesContext.getExternalContext();

		try {
			String pdfFileName = xDocumentGeneratorService.generatePdf("",paymentReceiptDto);
			HttpServletResponse response = (HttpServletResponse) externalContext.getResponse();
			response.reset();
			response.setContentType("application/pdf");
			response.setHeader("Content-Disposition", "attachment; filename="+pdfFileName);
			OutputStream browserStream = response.getOutputStream();
			//writePdf(browserStream, paymentReceiptDto);

			FileInputStream fis = new FileInputStream(pdfFileName);
			byte[] buffer = new byte[1024];
			int length = 0;
			while((length = fis.read(buffer)) != -1) {
				browserStream.write(buffer, 0, length);
			}

			browserStream.flush();
			browserStream.close();
			fis.close();

		} catch (Exception ex) {
			ex.printStackTrace();
		}
		facesContext.responseComplete();
	}

	*/
/*private void writePdf(OutputStream outputStream, PaymentReceiptDto paymentReceiptDto) throws Exception {

		DecimalFormat decimalFormat = new DecimalFormat("#,###.##");

		*//*
*/
/*Document document = new Document();
		PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream("receipt.pdf"));

		document.open();

		document.addTitle("BillsnPay Payment Receipt");
		document.addSubject("Payment Receipt");
		document.addKeywords("reciept, email");
		document.addAuthor("BillsnPay");
		document.addCreator("BillsnPay");

		String str = loadReceiptTemplate("receipt_template.html");

		String customer_name = "Josiah";
		String address = "No. 142, Adeleke Street";
		str = str.replace("${customer_name}", paymentReceiptDto.getCustomerName())
				.replace("${biller_name}", paymentReceiptDto.getBillerName())
				.replace("${biller_contact}", paymentReceiptDto.getBillerContact())
				.replace("${invoice_number}", paymentReceiptDto.getInvoiceNumber())
				.replace("${invoice_date}", paymentReceiptDto.getInvoiceDate())
				.replace("${amount}", paymentReceiptDto.getInvoiceAmount())
				.replace("${amount_paid}", convertToNaira(paymentReceiptDto.getAmountPaid()));

		String lineItems = "";
		double totalAmount = 0.0;

		Map<String, Object> lineItem = paymentReceiptDto.getLineItem();
		for(Map.Entry entryKey : lineItem.entrySet()) {
			lineItems += "<tr class=\"item-row\">" +
					"<td class=\"item-name\"><div class=\"delete-wpr\"><div>"+ entryKey.getKey() + "</div><a class=\"delete\" href=\"javascript:;\" title=\"Remove row\"></a></div></td>"
					+ "<td class=\"description\" colspan=\"2\"><div>" + entryKey.getKey() + "</div></td>"
					+ "<td><span class=\"price\" colspan=\"2\" style='float: right'>" + entryKey.getValue() + "</span></td>"
					+ "</tr>";
			totalAmount += Double.parseDouble(entryKey.getValue().toString());
		}

		str = str.replace("<tr id='replace'></tr>",lineItems)
		.replace("${sub_total_amount}",""+totalAmount)
		.replace("${total_amount}", "" + totalAmount);

		XMLWorkerHelper.getInstance().parseXHtml(writer, document, new StringReader(str));

		document.close();*//*
*/
/*

		*//*
*/
/*FileInputStream fis = new FileInputStream("receipt.pdf");
		byte[] buffer = new byte[1024];
		int length = 0;
		while((length = fis.read(buffer)) != -1) {
			outputStream.write(buffer, 0, length);
		}

		outputStream.close();
		fis.close();*//*
*/
/*
	}*//*


	*/
/*private String loadReceiptTemplate(final String file) {
		StringBuilder fileContent = new StringBuilder("");
		try(FileInputStream fis = new FileInputStream(file)){
			int length = 0;
			while((length = fis.read()) != -1){
				fileContent.append((char)length);
			}
		}catch(IOException ioe) {

		}
		return fileContent.toString();
	}*//*


	private String convertToNaira(String amount) {
		double amt = Double.parseDouble(amount) / 100;
		return ""+amt;
	}


}
*/
