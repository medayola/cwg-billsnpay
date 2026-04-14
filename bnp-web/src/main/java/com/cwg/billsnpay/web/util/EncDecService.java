package com.cwg.billsnpay.web.util;

/**
 * @Author Josiah Adetayo
 * @Email j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created November 11/26/2016 11:31 AM
 */
public interface EncDecService {

    String encrypt(String str);

    String decrypt(String str);

    String encodeUrl(String url);

    String decodeUrl(String url);

    String encryptAndEncode(String str);

    String decodeAndDecrypt(String str);
}
