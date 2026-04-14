package com.cwg.billsnpay.domain;

import com.cwg.billsnpay.domain.xtras.AbstractBaseEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * added manually
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: Jan 24, 2017 3:03:49 AM
 * -------------------------------------------------------------
 */
@Entity
@Table(name="ps_biller_settlement")
@Data
@Builder
@AllArgsConstructor
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class BillerSettlement extends AbstractBaseEntity implements java.io.Serializable {


    @Column(name="settlement_reference")
    private String settlementReference;

    @Column(name="settlement_amount")
    private BigDecimal settlementAmount;

    @Column(name="settled_by")
    private String settledBy;

    @Column(name = "settled_on")
    private ZonedDateTime settlementDate;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="settlement_status_id", nullable=false)
    private SettlementStatus settlementStatus;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="settlement_mode_id", nullable=false)
    private SettlementMode settlementMode;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="biller_id", nullable=false)
    private Biller biller;

    @Column(name="description")
    private String description;

    @Column(name="status", length=1)
    private Character status;

    @Column(name="checksum")
    private String checksum;

    @OneToMany(fetch=FetchType.LAZY, mappedBy="billerSettlement")
    @Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
    private Set<BillerSettlementPayment> billerSettlementPayments = new HashSet<>(0);


    public BillerSettlement() {
	}



}


