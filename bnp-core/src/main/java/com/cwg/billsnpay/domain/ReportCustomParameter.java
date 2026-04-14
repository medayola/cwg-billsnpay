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
 * @created : 8/25/17 12:27 PM
 */

@Entity
@Table(name="report_custom_parameter")
@Data
@Builder
@AllArgsConstructor
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class ReportCustomParameter  extends AbstractBaseEntity implements java.io.Serializable {

    @Column(name="name", unique=true, nullable=false, length=50)
    private String name;

    @ManyToOne(fetch= FetchType.LAZY)
    @JoinColumn(name="report_parameter_type_id")
    private ReportParameterType reportParameterType;

    @Column(name = "parameter_key")
    private String parameterKey;

    @Column(name="status", length=1)
    private Character status;

    @Column(name="checksum")
    private String checksum;

    public ReportCustomParameter(){

    }
}
