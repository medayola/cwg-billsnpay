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
 * @created : 8/25/17 12:34 PM
 */

@Entity
@Table(name="report_master")
@Data
@Builder
@AllArgsConstructor
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class ReportMaster extends AbstractBaseEntity implements java.io.Serializable {

    @Column(name="report_name")
    private String reportName;

    @ManyToOne(fetch= FetchType.LAZY)
    @JoinColumn(name="app_file_path_id")
    private AppFilePath appFilePath;

    @Column(name = "report_parameter_string")
    private String reportParameterString;

    @Column(name="status", length=1)
    private Character status;

    @Column(name="checksum")
    private String checksum;


    public ReportMaster(){

    }


}
