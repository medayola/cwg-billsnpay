package com.cwg.billsnpay.service.main.impl;

import com.cwg.billsnpay.service.main.MobileNumberValidatorService;
import org.springframework.stereotype.Service;

/**
 * @Author Josiah Adetayo
 * @Email j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created November 11/23/2016 10:53 AM
 */
@Service
public class MobileNumberValidatorServiceImpl implements MobileNumberValidatorService {

    /**
     * Validates the supplied phone number
     * @param mobileNumber
     * @return
     */
    @Override
    public String validate(String mobileNumber) {
        mobileNumber = mobileNumber.replaceAll("[^0-9]", "");

        mobileNumber =(mobileNumber.startsWith("2340"))?mobileNumber.replaceAll("^2340", "0"):
                (mobileNumber.startsWith("234"))? mobileNumber.replaceAll("^234","0"):mobileNumber;

        boolean result = mobileNumber.matches("^0[7-9][0-1]\\d{8}$");

        return mobileNumber;
    }
}
