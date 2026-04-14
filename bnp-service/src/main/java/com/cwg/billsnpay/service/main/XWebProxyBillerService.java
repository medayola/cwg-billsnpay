package com.cwg.billsnpay.service.main;

import com.cwg.billsnpay.domain.WebProxyBiller;
import com.cwg.billsnpay.dto.domain.WebProxyBillerDto;
import com.cwg.billsnpay.security.domain.XCurrentAppUserDto;

import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 4/25/17 1:37 PM
 */
public interface XWebProxyBillerService {

    Optional<WebProxyBiller> createWebProxyBiller(WebProxyBillerDto
                                                          webProxyBillerDto, XCurrentAppUserDto xCurrentAppUserDto);
}
