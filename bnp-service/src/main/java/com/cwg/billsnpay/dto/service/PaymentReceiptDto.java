package com.cwg.billsnpay.dto.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.Map;

/**
 * @Author Josiah Adetayo
 * @Email j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created November 11/28/2016 11:51 AM
 */
@Data
@Builder
@AllArgsConstructor
public class PaymentReceiptDto {

    private String customerName;
    private String customerAddress;
    private String billerName;
    private String billerContact;
    private String billerLogo;
    private String billerId;
    private String invoiceNumber;
    private String invoiceDate;
    private String billTransactionId;
    private String customerNumber;
    private String amountPaid;
    private String invoiceAmount;
    private double convenienceFee;
    private String convenienceDesc;
    private Map<String, Object> lineItem;
    private String consumerEmail;
    private String receiptFile;

    public PaymentReceiptDto() {
    }

    @Override
    public String toString() {
        return "PaymentReceiptDto{" +
                "customerName='" + customerName + '\'' +
                ", billerName='" + billerName + '\'' +
                ", billerContact='" + billerContact + '\'' +
                ", billerLogo='" + billerLogo + '\'' +
                ", invoiceNumber='" + invoiceNumber + '\'' +
                ", invoiceDate='" + invoiceDate + '\'' +
                ", amountPaid='" + amountPaid + '\'' +
                ", invoiceAmount='" + invoiceAmount + '\'' +
                ", convenienceFee=" + convenienceFee +
                ", convenienceDesc='" + convenienceDesc + '\'' +
                ", lineItem=" + lineItem +
                ", consumerEmail='" + consumerEmail + '\'' +
                '}';
    }
}
