package com.cwg.billsnpay.dto.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.ZonedDateTime;


/**
 * added manually
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: Jan 24, 2017 3:03:49 AM
 * -------------------------------------------------------------
 */
@Data
@Builder
@AllArgsConstructor
public class SentNotificationDto implements java.io.Serializable {


    private String id;

    private String statusDescription;

    private String recipientAddress;

    private String message;

    private String billerId;

    private ZonedDateTime timeSent;

    private String notificationStatus;

    private String messageType;

    private String notificationPurpose;

	public SentNotificationDto() {
	}

    @Override
    public String toString() {
        return "";
    }
}


