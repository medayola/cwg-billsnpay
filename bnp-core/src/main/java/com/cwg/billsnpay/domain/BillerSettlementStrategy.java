package com.cwg.billsnpay.domain;

import com.cwg.billsnpay.domain.xtras.AbstractBaseEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import javax.persistence.*;

/**
 * added manually
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: Jan 24, 2017 3:03:49 AM
 * -------------------------------------------------------------
 */
@Entity
@Table(name="ps_biller_settlement_strategy")
@Data
@Builder
@AllArgsConstructor
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class BillerSettlementStrategy extends AbstractBaseEntity implements java.io.Serializable {


    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="biller_id", nullable=false)
    private Biller biller;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="settlement_strategy_id", nullable=false)
    private SettlementStrategy settlementStrategy;

    @Column(name="status", length=1)
    private Character status;

    @Column(name="checksum")
    private String checksum;

	public BillerSettlementStrategy() {
	}



}


