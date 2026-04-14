package com.cwg.billsnpay.web.util;

import org.jasypt.util.text.BasicTextEncryptor;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;

/**
 * @Author Josiah Adetayo
 * @Email j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created November 11/26/2016 11:34 AM
 */
@Service
public class EncDecServiceImpl implements EncDecService {

    private static String password = "*%0987654321systempassword)(&^$#@!";

    @Override
    public String encrypt(String str) {
        String myEncryptedText = "";
        BasicTextEncryptor textEncryptor = new BasicTextEncryptor();
        textEncryptor.setPassword(password);
        myEncryptedText = textEncryptor.encrypt(str);

        return myEncryptedText;
    }

    @Override
    public String decrypt(String str) {
        String text = "";
        try {
            BasicTextEncryptor textEncryptor = new BasicTextEncryptor();
            textEncryptor.setPassword(password);
            text = textEncryptor.decrypt(str);
        } catch (Exception e) {
            return text;
        }
        return text;
    }

    @Override
    public String encodeUrl(String url) {
        String encodedUrl = null;
        try {
        encodedUrl = URLEncoder.encode(url, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            return encodedUrl;
        }
        return encodedUrl;
    }

    @Override
    public String decodeUrl(String url) {
        String encodedUrl = null;
        try {
            encodedUrl = URLDecoder.decode(url, "UTF-8");
        } catch (UnsupportedEncodingException e) {
           return encodedUrl;
        }
        return encodedUrl;
    }

    @Override
    public String encryptAndEncode(String str) {
        String encStr = encrypt(str);
        return encodeUrl(encStr);
    }

    @Override
    public String decodeAndDecrypt(String str) {
        System.err.println(""+str);
        String decStr = decodeUrl(str);
        System.err.println(""+decStr);
        return decrypt(decStr);
    }


}
