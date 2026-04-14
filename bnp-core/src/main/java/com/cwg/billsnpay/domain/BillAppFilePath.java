package com.cwg.billsnpay.domain;

import com.cwg.billsnpay.domain.xtras.AbstractBaseEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import javax.persistence.*;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 4/27/17 10:49 AM
 */

@Entity
@Table(name="bs_bill_app_file_path")
@Data
@Builder
@AllArgsConstructor
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class BillAppFilePath extends AbstractBaseEntity implements java.io.Serializable {

    @ManyToOne(fetch= FetchType.LAZY)
    @JoinColumn(name="bill_id", nullable=false)
    private Bill bill;


    @ManyToOne(fetch= FetchType.LAZY)
    @JoinColumn(name="app_file_path_id", nullable=false)
    private AppFilePath appFilePath;

    @Column(name="status", length=1)
    private Character status;

    @Column(name="checksum")
    private String checksum;


}
