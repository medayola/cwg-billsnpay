package com.cwg.billsnpay.service.main;

import com.cwg.billsnpay.domain.BillTransaction;
import com.cwg.billsnpay.dto.service.XGenericMailDto;
import com.cwg.billsnpay.security.domain.XCurrentAppUserDto;

import java.util.ArrayList;
import java.util.Map;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 11 23,2016 4:33 AM
 */
public interface XNotificationService {

    void createBillTransactionNotification(BillTransaction billTransaction, XCurrentAppUserDto currentUser, boolean isNewBill);

    void sendNotification(String notificationType, String consumerId, Map<String, String> optionalData) ;

    void sendMail(XGenericMailDto xGenericMailDto) throws InterruptedException;

    void sendMail(ArrayList<XGenericMailDto> xGenericMailDto) throws InterruptedException;
}
