package com.cwg.billsnpay.dto.service;

import com.cwg.billsnpay.dto.domain.ServicePredefinedInputDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 6/5/17 3:57 PM
 */
@Data
@Builder
@AllArgsConstructor
public class AdhocServiceDto implements Serializable{


    private BigDecimal maximumAmount;
    private BigDecimal minimumAmount;
    private String serviceName;
    private String serviceIdentifierName;
    private String callbackUrl;
    private String validationUrl;
    private String serviceDescription;
    private String serviceInputSchemeId;
    private List<ServicePredefinedInputDto> servicePredefinedInputDtoList;

}
