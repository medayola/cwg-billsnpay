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
@Table(name="bs_pledge_donation_transaction")
@Data
@Builder
@AllArgsConstructor
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class PledgeDonationTransaction extends AbstractBaseEntity implements java.io.Serializable {


    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="user_donor_pledge_id", nullable=false)
    private UserDonorPledge userDonorPledge;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="bill_transaction_id", nullable=false)
    private BillTransaction billTransaction;


    @Column(name="status", length=1)
    private Character status;

    @Column(name="checksum")
    private String checksum;


	public PledgeDonationTransaction() {
	}



}


