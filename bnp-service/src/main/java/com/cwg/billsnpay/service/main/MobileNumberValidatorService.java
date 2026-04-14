package com.cwg.billsnpay.service.main;

/**
 * @Author Josiah Adetayo
 * @Email j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created November 11/23/2016 10:50 AM
 */
public interface MobileNumberValidatorService {
    /**
     * Validates the supplied phone number
     * @param mobileNumber
     * @return
     */
    String validate(String mobileNumber);
}
