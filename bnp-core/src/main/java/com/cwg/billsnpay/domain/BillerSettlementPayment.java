package com.cwg.billsnpay.domain;

import com.cwg.billsnpay.domain.xtras.AbstractBaseEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import javax.persistence.*;
import java.math.BigDecimal;

/**
 * added manually
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: Jan 24, 2017 3:03:49 AM
 * -------------------------------------------------------------
 */
@Entity
@Table(name="ps_biller_settlement_payment")
@Data
@Builder
@AllArgsConstructor
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class BillerSettlementPayment extends AbstractBaseEntity implements java.io.Serializable {

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="payment_id", nullable=false)
    private Payment payment;


    @Column(name = "calculated_earnings")
    private BigDecimal calculatedEarnings;

    @Column(name = "calculated_processing_charge")
    private BigDecimal calculatedProcessingCharge;

    @Column(name = "calculated_settlement_amount")
    private BigDecimal calculatedSettlementAmount;


    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="biller_settlement_id", nullable=false)
    private BillerSettlement billerSettlement;

    @Column(name="status", length=1)
    private Character status;

    @Column(name="checksum")
    private String checksum;

	public BillerSettlementPayment() {
	}


    @Override
    public String toString() {
        return "BillerSettlementPayment{" +
                "payment=" + payment +
                ", billerSettlement=" + billerSettlement +
                '}';
    }
}


