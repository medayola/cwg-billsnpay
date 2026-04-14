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
@Table(name="bs_upload_batch_history")
@Data
@Builder
@AllArgsConstructor
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class UploadBatchHistory extends AbstractBaseEntity implements java.io.Serializable {


    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="bill_transaction_id", nullable=false)
    private BillTransaction billTransaction;


    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="upload_batch_id", nullable=false)
    private UploadBatch uploadBatch;

    @Column(name="uploaded_date")
    private ZonedDateTime uploadedDate;

    @Column(name = "batch_reference")
    private String batchReference;


    @Column(name="status", length=1)
    private Character status;

    @Column(name="checksum")
    private String checksum;



	public UploadBatchHistory() {
	}


    @Override
    public String toString() {
        return "UploadBatchHistory{" +
                "billTransaction=" + billTransaction +
                ", uploadBatch=" + uploadBatch +
                ", uploadedDate=" + uploadedDate +
                ", batchReference='" + batchReference + '\'' +
                ", status=" + status +
                ", checksum='" + checksum + '\'' +
                '}';
    }
}


