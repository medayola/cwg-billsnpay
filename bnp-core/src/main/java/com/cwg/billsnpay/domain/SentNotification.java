package com.cwg.billsnpay.domain;

import com.cwg.billsnpay.domain.xtras.AbstractBaseEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import javax.persistence.*;
import java.time.ZonedDateTime;

/**
 * added manually
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: Jan 24, 2017 3:03:49 AM
 * -------------------------------------------------------------
 */
@Entity
@Table(name="ns_sent_notification")
@Data
@Builder
@AllArgsConstructor
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class SentNotification extends AbstractBaseEntity implements java.io.Serializable {


    @Column(name="recipient_address")
    private String recipientAddress;

    @Column(name="message")
    private String message;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="biller_id", nullable=false)
    private Biller biller;

    @Column(name="time_sent")
    private ZonedDateTime timeSent;

    @Column(name = "status_description")
    private String statusDescription;

    @Column(name="notification_status")
    private String notificationStatus;

    @Column(name="message_type")
    private String messageType;

    @Column(name="notification_purpose")
    private String notificationPurpose;


    @Column(name="status", length=1)
    private Character status;

    @Column(name="checksum")
    private String checksum;

	public SentNotification() {
	}


    @Override
    public String toString() {
        return "SentNotification{" +
                "recipientAddress='" + recipientAddress + '\'' +
                ", message='" + message + '\'' +
                ", biller=" + biller +
                ", timeSent=" + timeSent +
                ", notificationStatus='" + notificationStatus + '\'' +
                ", messageType='" + messageType + '\'' +
                ", notificationPurpose='" + notificationPurpose + '\'' +
                ", status=" + status +
                ", checksum='" + checksum + '\'' +
                '}';
    }
}


