package com.cwg.billsnpay.service.main.impl;

import com.cwg.billsnpay.domain.*;
import com.cwg.billsnpay.domain.Currency;
import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.domain.SentNotificationDto;
import com.cwg.billsnpay.dto.domain.SwitchBillPaymentDto;
import com.cwg.billsnpay.dto.service.*;
import com.cwg.billsnpay.exception.ModelNotFoundException;
import com.cwg.billsnpay.service.gen.BillDiscountSettingService;
import com.cwg.billsnpay.service.gen.BillTransactionService;
import com.cwg.billsnpay.service.main.*;
import com.cwg.billsnpay.util.EnglishNumberToWords;
import com.google.gson.Gson;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.tool.xml.Pipeline;
import com.itextpdf.tool.xml.XMLWorker;
import com.itextpdf.tool.xml.XMLWorkerHelper;
import com.itextpdf.tool.xml.html.Tags;
import com.itextpdf.tool.xml.parser.XMLParser;
import com.itextpdf.tool.xml.pipeline.css.CSSResolver;
import com.itextpdf.tool.xml.pipeline.css.CssResolverPipeline;
import com.itextpdf.tool.xml.pipeline.end.PdfWriterPipeline;
import com.itextpdf.tool.xml.pipeline.html.AbstractImageProvider;
import com.itextpdf.tool.xml.pipeline.html.HtmlPipeline;
import com.itextpdf.tool.xml.pipeline.html.HtmlPipelineContext;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.inject.Inject;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.StringReader;
import java.security.InvalidParameterException;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static com.cwg.billsnpay.domain.xtras.AppConstant.SentNotificationConstants.NOTIFICATION_TYPE_EMAIL;

/**
 * @Author Josiah Adetayo
 * @Email j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created November 11/29/2016 10:07 AM
 */
@Service
public class XDocumentGeneratorServiceImpl implements XDocumentGeneratorService {

    private static Logger LOGGER = LoggerFactory.getLogger(XDocumentGeneratorServiceImpl.class);

    @Inject private XNotificationService xNotificationService;

    @Inject private XTemplateService xTemplateService;
    //@Getter@Setter
    //@Inject

    private final XBillTransactionService xBillTransactionService;
    @Inject private XPaymentService xPaymentService;
    @Inject private XUserService xUserService;

    @Inject private BillTransactionService billTransactionService;

    @Inject private BillDiscountSettingService billDiscountSettingService;
   // @Autowired
    public XDocumentGeneratorServiceImpl(
            XBillTransactionService xBillTransactionService){

        this.xBillTransactionService = xBillTransactionService;
    }


    @Value("${biller.image.file.path}")
    String billerImageFilePath;


    private XMLParser getXmlParser(Document document , PdfWriter writer){

        HtmlPipelineContext htmlContext = new HtmlPipelineContext(null);
        htmlContext.setTagFactory(Tags.getHtmlTagProcessorFactory());
        htmlContext.setImageProvider(new AbstractImageProvider() {
            public String getImageRootPath() {
                return billerImageFilePath;
            }
        });

        CSSResolver cssResolver =
                XMLWorkerHelper.getInstance().getDefaultCssResolver(true);
        Pipeline<?> pipeline =
                new CssResolverPipeline(cssResolver,
                        new HtmlPipeline(htmlContext,
                                new PdfWriterPipeline(document, writer)));

        XMLWorker worker = new XMLWorker(pipeline, true);
        return new XMLParser(worker);

    }


    /**
     * called by the blokes to generate a decent receipt
     * @param filePath
     * @param paymentReceiptDto
     * @param sendReceipt
     * @return
     * @throws IOException
     * @throws DocumentException
     */
    @Override
    public String generatePdf(String filePath, PaymentReceiptDto paymentReceiptDto, boolean sendReceipt) throws IOException, DocumentException {

        LOGGER.debug("reusing the generate verions with all the whistles");
        String fileName = generatePdf(filePath, paymentReceiptDto.getBillTransactionId());
        Optional<BillTransaction> billTransaction = xBillTransactionService
                .findBillTransaction(paymentReceiptDto.getBillTransactionId());

        // Get the mail recipient
        List<String> mailRecipient = new ArrayList<>();
        mailRecipient.add(paymentReceiptDto.getConsumerEmail());

        //LOGGER.debug("Attached Receipt Content {}", str);


        // Build the Extra Object
        Map<String, Object> extraObject = new HashMap<>();
        extraObject.put("billerName",paymentReceiptDto.getBillerName());
        extraObject.put("firstName",paymentReceiptDto.getCustomerName());
        extraObject.put("verified", billTransaction.get().getBill().getBiller().isVerified());

        //for adding phone number to be paid
        if(paymentReceiptDto.getCustomerNumber() != null){
            extraObject.put("phoneNumber", paymentReceiptDto.getCustomerNumber());

        }

        extraObject.put("attachedFile", fileName);
        LOGGER.debug("Finished building the Extra Object Map{}", extraObject);


        //add this object for notification history tracking
        SentNotificationDto sentNotificationDto
                          = SentNotificationDto.builder()
                .billerId(paymentReceiptDto.getBillerId())
                .recipientAddress(mailRecipient.toString())
                .notificationPurpose("Payment Receipt")
                .messageType(NOTIFICATION_TYPE_EMAIL)
                .build();


        XGenericMailDto xGenericMailDto = XGenericMailDto.builder()
                .messageId("ebpp")
                .countryId("")
                .sentNotificationDto(sentNotificationDto)
                .emailBody("Dear Customer, ")
                .emailSubject("Payment Receipt")
                .emailRecipients(mailRecipient)
                .extraObject(extraObject)
                .notificationTemplateType(AppConstant.NotificationTemplateType.PAYMENT_RECEIPT)
                .build();

        LOGGER.debug("Finished building the XGenericMailDto {}", xGenericMailDto);
        try {
            LOGGER.debug("About sending mail with receipt attachment request");
            xNotificationService.sendMail(xGenericMailDto);
            LOGGER.debug("Completed mail with receipt attachment request", extraObject);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        LOGGER.debug("Completed building the PDF file {}", fileName);
        return fileName;
    }

    @Override
    public String generateInvoice(String filePath, String billTransactionId) throws Exception {

        LOGGER.debug("about to generate invoice for transaction id {} ", billTransactionId);
        if(StringUtils.isEmpty(filePath)){
            throw new InvalidParameterException("file path must be specified");
        }
        BillTransaction billTransaction = billTransactionService.findByID(billTransactionId).orElseThrow(()->
                new ModelNotFoundException("invalid bill transaction id"));


        String logo = AppConstant.DEFAULT_LOGO;

        if(billTransaction.getBill().getBiller().getAppFilePath() != null){
            logo = new StringBuilder(billerImageFilePath)
                    .append(billTransaction.getBill().getBiller().getAppFilePath().getFileName())
                    .append(".")
                    .append(billTransaction.getBill().getBiller().getAppFilePath().getFileType())
                    .toString();
        }

        String customerName = billTransaction.getNameOnReciept();
        AppUser appUser = billTransaction.getAppUser();
        FormattedAddress consumerAddress =
                FormattedAddress.builder().addressLine1("").addressLine2("")
                        .addressLine3("").build();

        LOGGER.debug("checking for the consumer user address");
        // Check for the availability of the consumer user
        if(appUser != null) {
            LOGGER.debug("about finding the user address of the appUser {} ", appUser.getId());
            consumerAddress = xUserService.getFormattedUserAddress(appUser);
        }


        DateTimeFormatter format = DateTimeFormatter
                .ofPattern("MMM d yyyy  hh:mm a");

        LOGGER.debug("getting the invoice date");
        String invoiceDate = billTransaction.getCreatedDate().format(format);

        LOGGER.debug("this is the invoice date {} ", invoiceDate);
        String invoiceNumber = billTransaction.getBillReference();

        LOGGER.debug("about to get the custom bill dto");
        Optional<CustomBillDtoWrapper> customBillDtoWrapperOptional =
                xBillTransactionService
                        .findBillTransactionBreakdown(billTransaction.getId());

        //get the amount paid
        String invoiceAmount = AppConstant.decimalFormat
                .format(customBillDtoWrapperOptional.get().getAmountPayable());


        String fileName = new StringBuffer(invoiceNumber)
                .append("_invoice.pdf")
                .toString();

        LOGGER.debug("File Path: {}",filePath);


        Document document = new Document();
        PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(new StringBuffer(filePath)
                .append(fileName)
                .toString()));

        document.open();

        document.add(new Chunk(""));

        document = setDocumentProperties(document);


        LOGGER.debug("about building the biller address");

        FormattedAddress billerAddress = xUserService
                .formattAddress(billTransaction.getBill().getBiller().getAddress());

        LOGGER.debug("after getting the formatted user address");


        //bug the library does not display the naira symbol for some reason
        String currencySymbol = (billTransaction.getTransactionCurrency().getId()
                .equals(AppConstant.Currency.NAIRA)) ? "NGN " : billTransaction.getTransactionCurrencySymbol();


        String billerContact = (billTransaction.getBill().getBiller().getAppUser().getEmail() != null)?
        billTransaction.getBill().getBiller().getAppUser().getEmail() : "";

        String discountedAmount = "";
        boolean discountApplied = false;


        String amountPaid = invoiceAmount;


        String amountPaidWithCurrency = currencySymbol + amountPaid;



                LOGGER.debug("build default parameters");
        Map<String, Object> params =
                buildReceiptParameters(customerName,
                        billTransaction.getBillName(),
                        logo,
                        billerContact,
                        consumerAddress,
                        billerAddress,
                        invoiceNumber, invoiceDate,
                        amountPaidWithCurrency,
                        customBillDtoWrapperOptional.get().getCustomBillDto().getCustomBillItemDtos(),
                        billTransaction.getBill().getName(),
                        billTransaction.getMemberUniqueNumber(),
                        amountPaid,
                        discountedAmount,
                        discountApplied,
                        invoiceAmount,
                        billTransaction.getTransactionCurrency()
                );

        LOGGER.debug("about to get the extra parameters ");

        if(!StringUtils.isEmpty(billTransaction.getExtraInvoiceData())){
            HashMap<String, String> extraData =
                    new Gson().fromJson(billTransaction.getExtraInvoiceData(), LinkedHashMap.class);

            extraData.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .forEach(entry -> {
                        String key = entry.getKey();

                        if(key.contains("[") && key.contains("]")){
                            LOGGER.debug("array type found");
                            //get the stripped key settings
                            int index = key.indexOf('[');
                            String calculatedKey = key.substring(0, index);
                            LOGGER.debug("calculated key is {} ", calculatedKey);

                            if(params.containsKey(calculatedKey)) {
                                List<String> found = (List)params.get(calculatedKey);
                                found.add(extraData.get(key));
                                //add it back
                                params.put(calculatedKey, found);
                            }else{
                                List<String> newList = new ArrayList<>();
                                newList.add(extraData.get(key));
                                params.put(calculatedKey, newList);
                            }

                        }else{
                            LOGGER.debug("normal string key");
                            params.put(key, extraData.get(key));
                        }

                    } );


        }



        Optional<String> stringOptional
                = xTemplateService.process(billTransaction.getBill().getInvoiceTemplate(),
                params);

        LOGGER.debug(stringOptional.get());
        getXmlParser(document, writer).parse(new StringReader(stringOptional.get()));
        document.close();

        //LOGGER.debug("Receipt Content {}", str);

        LOGGER.debug("Completed building the PDF file {}", fileName);
        return fileName;


    }

    @Override
    public String generatePdf(String filePath, String billTransactionId) throws IOException, DocumentException{


        LOGGER.debug("Validating the Required parameters");
        if(xBillTransactionService == null || billTransactionId == null
                || billTransactionId.isEmpty() || filePath == null) {
            LOGGER.debug("Expected parameters failed validation billTransactionService {} \nbillTransaction ID {} " +
                            "\nfile path {}",
                    xBillTransactionService, billTransactionId, filePath);

            return null;
        }

        Optional<BillTransaction> billTransaction = xBillTransactionService
                .findBillTransaction(billTransactionId);

        // Check of the availability of the bill transaction
        if(!billTransaction.isPresent()) {
            LOGGER.debug("The Bill transaction was not found ******");
            return null;
        }


        /**
         * Retrive the biller and consumer information
         */
        Bill bill = billTransaction.get().getBill();
        Biller biller = bill.getBiller();

        String billerName = biller.getName();
        String billerContact = "";

        String billerLogo = AppConstant.DEFAULT_LOGO;


        if(biller.getAppFilePath() != null){

            billerLogo = new StringBuilder(billerImageFilePath)
                    .append(biller.getAppFilePath().getFileName())
                    .append(".")
                    .append(biller.getAppFilePath().getFileType())
                    .toString();
        }

        LOGGER.info("Biller Logo {}", billerLogo);

        Optional<Payment> payment = xPaymentService.getLastPaymentRecord(billTransaction.get());
        Optional<List<SwitchBillPaymentDto>> switchBillPaymentDtoList =
                xPaymentService.findSwitchBillPaymentByBillRef(
                billTransaction.get().getBillReference()
        );

        if(! switchBillPaymentDtoList.isPresent())  {
            LOGGER.debug("*** The Invoice/Reciept number is Not Found!");
            return null;
        }
        // Retrieve the Receipt Number for the transaction based on the switch
        SwitchBillPaymentDto switchBillPayment = switchBillPaymentDtoList.get().get(0);
        LOGGER.debug("The Invoice/Transaction number {}", switchBillPayment.getSwitchTransactionId());

        String customerName = billTransaction.get().getNameOnReciept();
        String invoiceAmount = billTransaction.get().getAmountPayable().toString();
        AppUser appUser = billTransaction.get().getAppUser();
        FormattedAddress consumerAddress =
                FormattedAddress.builder().addressLine1("").addressLine2("")
                        .addressLine3("").build();

        LOGGER.debug("checking for the consumer user address");
        // Check for the availability of the consumer user
        if(appUser != null) {
            LOGGER.debug("about finding the user address of the appUser {} ", appUser.getId());
            consumerAddress = xUserService.getFormattedUserAddress(appUser);
        }

        LOGGER.debug("about to format the date");

        DateTimeFormatter format = DateTimeFormatter
                .ofPattern("MMM d yyyy  hh:mm a");


        LOGGER.debug("getting the invoice date");
        String invoiceDate = payment.get().getPaymentDate().format(format);

        LOGGER.debug("this is the invoice date {} ", invoiceDate);

        String invoiceNumber = payment.get().getPaymentReference();

        LOGGER.debug("about to get the custom bill dto");
        Optional<CustomBillDtoWrapper> customBillDtoWrapperOptional =
                xBillTransactionService
                        .findBillTransactionBreakdown(billTransaction.get().getId());

        //get the amount paid


        String fileName = new StringBuffer(invoiceNumber)
                .append("_receipt.pdf")
                .toString();

        LOGGER.debug("File Path: {}",filePath);

        Document document = new Document();
        PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(new StringBuffer(filePath)
                .append(fileName)
                .toString()));

        document.open();

        document.add(new Chunk(""));

        document = setDocumentProperties(document);


        LOGGER.debug("about building the biller address");

        FormattedAddress billerAddress = xUserService
                .formattAddress(biller.getAddress());

        LOGGER.debug("after getting the formatted user address");

        //bug the library does not display the naira symbol for some reason
        String currencySymbol = (billTransaction.get().getTransactionCurrency().getId()
                .equals(AppConstant.Currency.NAIRA)) ? "NGN " : billTransaction.get().getTransactionCurrencySymbol();



        String amountPaid = AppConstant.decimalFormat.format(payment.get().getAmountPaid());

        String amountPaidPlusCurrency =currencySymbol + amountPaid;
        String discountedAmount = "";
        boolean discountApplied = false;
        //TODO; this will cast if the user paid partially

            if(billTransaction.get().getAmountPayable().compareTo(payment.get().getAmountPaid()) > 0){
                discountApplied = true;
                discountedAmount = AppConstant.decimalFormat
                        .format((billTransaction.get().getAmountPayable().subtract(payment.get().getAmountPaid())));
            }



        LOGGER.debug("building the params");

        Map<String, Object> params =
                buildReceiptParameters(customerName,
                        billerName,
                        billerLogo,
                        billerContact,
                        consumerAddress,
                        billerAddress,
                        invoiceNumber,
                        invoiceDate,
                        amountPaidPlusCurrency,
                        customBillDtoWrapperOptional.get().getCustomBillDto().getCustomBillItemDtos(),
                        bill.getName(),
                        billTransaction.get().getMemberUniqueNumber(),
                        amountPaid,
                        discountedAmount,
                        discountApplied,
                        invoiceAmount,
                        billTransaction.get().getTransactionCurrency()
                        );

{

        }


        Optional<String> stringOptional
                = xTemplateService.process(billTransaction.get().getBill().getReceiptTemplate(),
                params);

        LOGGER.debug(stringOptional.get());
        getXmlParser(document, writer).parse(new StringReader(stringOptional.get()));
        document.close();

        //LOGGER.debug("Receipt Content {}", str);

        LOGGER.debug("Completed building the PDF file {}", fileName);
        return fileName;
    }


    private Document setDocumentProperties(final Document document) {
        document.addTitle("BillsnPay Payment Receipt");
        document.addSubject("Payment Receipt");
        document.addKeywords("reciept, email");
        document.addAuthor("BillsnPay");
        document.addCreator("BillsnPay");

        return document;
    }


    private Map<String ,Object> buildReceiptParameters(String customerName,
                                                       String billerName,
                                                       String billerLogo,
                                                       String billerContact,
                                                       FormattedAddress consumerAddress,
                                                       FormattedAddress billerAddress,
                                                       String invoiceNumber,
                                                       String invoiceDate,
                                                       String amountPaid,
                                                       List<CustomBillItemDto> items,
                                                       String billName,
                                                       String uniqueNumber,
                                                       String amountPaidNoCurrency,
                                                       String discountedAmount,
                                                       boolean discountApplied,
                                                       String invoiceAmount,
                                                       Currency currency
                                                       ){

        LOGGER.debug("about to build parameter hashmap");
        Map<String, Object> params = new HashMap<>();


        params.put("consumerAddressPresent", false);
        params.put("billerAddressPresent", false);
        //if the address is present
        if(consumerAddress.toString().trim().length() > 3){
            params.put("consumerAddressPresent", true);

        }
        if(billerAddress.toString().trim().length() > 3){
            params.put("billerAddressPresent", true);
        }

        params.put("customer_name", customerName);
        params.put("biller_name", billerName);
        params.put("bill_name", billName);
        params.put("biller_logo", billerLogo);
        params.put("biller_contact", billerContact);
        params.put("customer_address", consumerAddress);
        params.put("member_number", (uniqueNumber != null) ? uniqueNumber : "N/A");

        params.put("customer_address_line_1", consumerAddress.getAddressLine1());
        params.put("customer_address_line_2", consumerAddress.getAddressLine2());
        params.put("customer_address_line_3", consumerAddress.getAddressLine3());

        params.put("biller_address_line_1", billerAddress.getAddressLine1());
        params.put("biller_address_line_2", billerAddress.getAddressLine2());
        params.put("biller_address_line_3", billerAddress.getAddressLine3());
        params.put("biller_address", billerAddress);

        params.put("items", items);

        params.put("invoice_number", invoiceNumber);
        params.put("invoice_date", invoiceDate);
        params.put("amount_paid", amountPaid);

        //for invoice to use the invoice amount key instead
        params.put("invoice_amount", invoiceAmount);

        params.put("discount_applied", discountApplied);
        params.put("discounted_amount", discountedAmount);

        params.put("amount_paid_no_currency", amountPaidNoCurrency);
        String currencySymbol = (currency.getId()
                .equals(AppConstant.Currency.NAIRA)) ? "N" : currency.getSymbol();

        params.put("payment_currency", currencySymbol);



        try{

            LOGGER.debug("will try to convert amount to words");

            LOGGER.debug("about to get a big int ");
            String stripped = amountPaidNoCurrency.replace(",","");
            LOGGER.debug("stripped is {} ", stripped);

            String whole = stripped.substring(0, stripped.indexOf('.'));
            LOGGER.debug("whole is {} ", whole);

            String fraction = stripped.substring(stripped.indexOf('.') + 1, stripped.length());

            LOGGER.debug("fraction is {} ", fraction);
            String amounInWords =  EnglishNumberToWords.convert( whole ) +" "+currency.getShortName() ;
                 amounInWords = ("zero".equalsIgnoreCase(EnglishNumberToWords.convert(fraction))) ? amounInWords :
                         amounInWords +  " , "
                                 + EnglishNumberToWords.convert( fraction ) + " " + currency.getFractionName();
             amounInWords = amounInWords + " only";


            params.put("amount_in_words", StringUtils.capitalize(amounInWords));


        }catch (Exception e){

        }

        return params;
    }


/*


    private String convertToNaira(String amount) {
        double amt = Double.parseDouble(amount) * 100;
        return ""+amt;
    }

    private String formatNumber(String strAmount) {
        if(strAmount == null || strAmount.isEmpty())
            return "0.0";
        return String.format("%,.2f", Double.parseDouble(strAmount));
    }

    private static String formatDate(String date) {
        int count = StringUtils.countMatches(date, "-");
        int index = -1;
        // Check for a space between Date and Time and add the Time T Letter
        date = date.replace(" ","T");

        if(count > 2) {
            // Due to the extra information for the ZonedDateTime
            index = date.lastIndexOf("-");
        }

        date = (index >= 0)?date.substring(0, index) : date;
        return (LocalDateTime
                .parse(date)
                .format(DateTimeFormatter.ofPattern("dd MMMM yyyy HH:mm a")));
    }

    private ByteArrayOutputStream buildOutputStream(File file) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

        FileInputStream fis = null;
        try {
            fis = new FileInputStream(file);
            byte[] buffer = new byte[1024];
            int length = 0;

            while((length = fis.read(buffer)) != -1) {
                byteArrayOutputStream.write(buffer, 0, length);
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }finally {
            try {
                fis.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        return byteArrayOutputStream;
    }
*/

}
