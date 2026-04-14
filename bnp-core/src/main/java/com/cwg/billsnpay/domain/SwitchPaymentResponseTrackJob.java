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
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 6/12/17 2:27 PM
 */

@Entity
@Table(name="ps_switch_payment_response_track_job")
@Data
@Builder
@AllArgsConstructor
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class SwitchPaymentResponseTrackJob  extends AbstractBaseEntity implements java.io.Serializable {


    @Column(name = "retry_count")
    private int retryCount;

    @Column(name = "trigger_time")
    private ZonedDateTime triggerTime;

    @Column(name="status", length=1)
    private Character status;

    @Column(name="checksum")
    private String checksum;

    @ManyToOne(fetch= FetchType.LAZY)
    @JoinColumn(name="switch_bill_payment_id")
    private SwitchBillPayment switchBillPayment;

    public SwitchPaymentResponseTrackJob() {
    }

}
