package com.cwg.billsnpay.service.main;

import com.cwg.billsnpay.dto.service.PaymentReceiptDto;
import com.itextpdf.text.DocumentException;

import java.io.IOException;

/**
 * @Author Josiah Adetayo
 * @Email j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created November 11/29/2016 9:27 AM
 */
public interface XDocumentGeneratorService {

    String generatePdf(String filePath, PaymentReceiptDto paymentReceiptDto, boolean sendReceipt) throws IOException, DocumentException;

    String generatePdf(String filePath, String billTransactionId) throws IOException, DocumentException;

    String generateInvoice(String filePath, String billTransactionId) throws Exception;
}
