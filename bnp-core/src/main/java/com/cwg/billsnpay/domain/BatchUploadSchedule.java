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
@Table(name="bs_batch_upload_schedule")
@Data
@Builder
@AllArgsConstructor
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class BatchUploadSchedule extends AbstractBaseEntity implements java.io.Serializable {


    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="upload_batch_id", nullable=false)
    private UploadBatch uploadBatch;

    @Column(name = "scheduled_date")
    private ZonedDateTime scheduledDate;

    @Column(name="status", length=1)
    private Character status;

    @Column(name="checksum")
    private String checksum;

    @Column(name="batch_upload_status")
    private Character batchUploadStatus;

	public BatchUploadSchedule() {
	}


    @Override
    public String toString() {
        return "BatchUploadSchedule{" +
                "uploadBatch=" + uploadBatch +
                ", scheduledDate=" + scheduledDate +
                ", status=" + status +
                ", checksum='" + checksum + '\'' +
                '}';
    }
}


