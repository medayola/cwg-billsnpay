package com.cwg.billsnpay.web.controller.vm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Author Josiah Adetayo
 * @Email j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created November 11/20/2016 4:16 PM
 */
@Data
@Builder
@AllArgsConstructor
public class CustomPaymentMethodDto implements java.io.Serializable {

    private static final long serialVersionUID = 8941741625434552821L;

    /**
     * The properties for the Payment Method DTO and every other related items
     */
    private String id;
    private String appFilePathId;
    private String name;
    private String description;
    private boolean additionalProcessingFeeFlag;
    private BigDecimal processingFeePercentage;
    private BigDecimal processingFeeFlatRateAmount;
    private String switchTransactionResponseFieldName;
    private String callBackUrl;
    private String paymentProcessorUrl;
    private String fileName;
    private String fileType;

    public CustomPaymentMethodDto() {
    }

    @Override
    public String toString() {
        return "CustomPaymentMethodDto{" +
                "id='" + id + '\'' +
                ", appFilePathId='" + appFilePathId + '\'' +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", additionalProcessingFeeFlag=" + additionalProcessingFeeFlag +
                ", processingFeePercentage=" + processingFeePercentage +
                ", processingFeeFlatRateAmount=" + processingFeeFlatRateAmount +
                ", callBackUrl='" + callBackUrl + '\'' +
                ", paymentProcessorUrl='" + paymentProcessorUrl + '\'' +
                ", fileName='" + fileName + '\'' +
                ", fileType='" + fileType + '\'' +
                '}';
    }
}
