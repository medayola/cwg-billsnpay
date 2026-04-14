package com.cwg.billsnpay.service.main;


import com.cwg.billsnpay.dto.service.QrCode;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : May 12, 2016 5:01 PM
 */
public interface QrGenService {

    QrCode generateCodeForUrl(String url);
}
