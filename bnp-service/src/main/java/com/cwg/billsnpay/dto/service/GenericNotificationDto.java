package com.cwg.billsnpay.dto.service;

import com.cwg.billsnpay.dto.domain.NotificationJobDto;
import lombok.Data;

import java.io.Serializable;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 11 25,2016 6:30 AM
 */

@Data
public class GenericNotificationDto implements Serializable{


    private NotificationJobDto notificationJobDto;

    private String recipientUserId;

    private String token;

    @Override
    public String toString() {
        return "GenericNotificationDto{" +
                "notificationJobDto=" + notificationJobDto +
                ", recipientUserId='" + recipientUserId + '\'' +
                '}';
    }
}
