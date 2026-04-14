package com.cwg.billsnpay.domain;

import com.cwg.billsnpay.domain.xtras.AbstractBaseEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import javax.persistence.*;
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
@Table(name="bs_upload_batch")
@Data
@Builder
@AllArgsConstructor
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class UploadBatch extends AbstractBaseEntity implements java.io.Serializable {



    @Column(name="recurrent_flag", length=1)
    private Character recurrentFlag;

    @Column(name="recurrent_frequency", length=1)
    private Character recurrentFrequency;

    @Column(name="batch_end_date")
    private ZonedDateTime batchEndDate;

    @Column(name="batch_start_date")
    private ZonedDateTime batchStartDate;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="bill_id", nullable=false)
    private Bill bill;

    @Column(name="bill_header_template")
    private String billHeaderTemplate;

    @Column(name="status", length=1)
    private Character status;

    @Column(name="checksum")
    private String checksum;


    @Transient
    public String getBillName(){

        return ((customBillHeader != null)? customBillHeader : bill.getName());
    }

    /**
     * custom header that overrides whatever is stored in the bill definition
     */
    @Column(name="custom_bill_header")
    private String customBillHeader;

    @OneToMany(fetch=FetchType.LAZY, mappedBy="uploadBatch")
    @Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
    private Set<UploadBatchConsumer> uploadBatchConsumers = new HashSet<>(0);


    @OneToMany(fetch=FetchType.LAZY, mappedBy="uploadBatch")
    @Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
    private Set<BatchUploadSchedule> batchUploadSchedules = new HashSet<>(0);


    @OneToMany(fetch=FetchType.LAZY, mappedBy="uploadBatch")
    @Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
    private Set<UploadBatchHistory> uploadBatchHistories = new HashSet<>(0);

    @OneToMany(fetch=FetchType.LAZY, mappedBy="uploadBatch")
    @Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
    private Set<BillTransaction> billTransactions = new HashSet<>(0);

	public UploadBatch() {
	}


    @Override
    public String toString() {
        return "UploadBatch{" +
                "recurrentFlag=" + recurrentFlag +
                ", recurrentFrequency=" + recurrentFrequency +
                ", batchStartDate=" + batchStartDate +
                ", billHeaderTemplate='" + billHeaderTemplate + '\'' +
                ", status=" + status +
                ", checksum='" + checksum + '\'' +
                '}';
    }
}


