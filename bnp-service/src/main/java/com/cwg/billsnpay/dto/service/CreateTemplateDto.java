package com.cwg.billsnpay.dto.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 7/4/17 12:16 PM
 */
@Builder
@Data
@AllArgsConstructor
public class CreateTemplateDto implements Serializable {

    private String name;

    private String fileName;

    private String fileExtension;

    private String templateTypeId;

}
