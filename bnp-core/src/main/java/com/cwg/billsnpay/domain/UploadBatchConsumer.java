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
@Table(name="bs_upload_batch_consumer")
@Data
@Builder
@AllArgsConstructor
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class UploadBatchConsumer extends AbstractBaseEntity implements java.io.Serializable {


    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="upload_batch_id", nullable=false)
    private UploadBatch uploadBatch;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="consumer_user_id", nullable=false)
    private AppUser appUser;

    /**
     * used to store dynamic json used to create dynamic field for consumer
     */
    @Column(name="consumer_dynamic_field")
    private String consumerDynamicField;

    @Column(name="unique_id")
    private String uniqueId;

    @Column(name="status", length=1)
    private Character status;

    @Column(name="checksum")
    private String checksum;

	public UploadBatchConsumer() {
	}


    @Override
    public String toString() {
        return "UploadBatchConsumer{" +
                "uploadBatch=" + uploadBatch +
                ", appUser=" + appUser +
                ", status=" + status +
                ", checksum='" + checksum + '\'' +
                '}';
    }
}


