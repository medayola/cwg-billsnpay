package com.cwg.billsnpay.domain;

import com.cwg.billsnpay.domain.xtras.AbstractBaseEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import javax.persistence.*;
import java.util.HashSet;
import java.util.Set;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 8/25/17 12:23 PM
 */

@Entity
@Table(name="report_parameter_type"
        , uniqueConstraints = @UniqueConstraint(columnNames="name"))
@Data
@Builder
@AllArgsConstructor
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class ReportParameterType extends AbstractBaseEntity implements java.io.Serializable{


    @Column(name="name", unique=true, nullable=false, length=50)
    private String name;

    @Column(name="html_code")
    private String htmlCode;

    @Column(name="processor")
    private String processor;

    @Column(name="status", length=1)
    private Character status;

    @Column(name="checksum")
    private String checksum;

    @OneToMany(fetch=FetchType.LAZY, mappedBy="reportParameterType")
    @Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
    private Set<ReportCustomParameter> reportCustomParameters = new HashSet<>(0);


    public ReportParameterType(){

    }

}
