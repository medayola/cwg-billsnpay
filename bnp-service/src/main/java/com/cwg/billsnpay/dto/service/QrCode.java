package com.cwg.billsnpay.dto.service;

import lombok.Builder;
import lombok.Data;

import java.io.File;
import java.io.Serializable;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : May 13, 2016 8:58 AM
 */
@Builder
@Data
public class QrCode implements Serializable {

    private File generatedQrCode;

    private String fileName;
}
