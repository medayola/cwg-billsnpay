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
 * added manually
 * @author : Chukwudum Ekwueme
 * @email *: chidumekekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @date **: Jan 24, 2017 3:03:49 AM
 * -------------------------------------------------------------
 */
@Entity
@Table(name="ps_settlement_strategy"
, uniqueConstraints = @UniqueConstraint(columnNames={"name"}))
@Data
@Builder
@AllArgsConstructor
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class SettlementStrategy extends AbstractBaseEntity implements java.io.Serializable {

    @Column(name="name")
    private String name;

    @Column(name="description")
    private String description;

    @Column(name="status", length=1)
    private Character status;

    @Column(name="checksum")
    private String checksum;

    @OneToMany(fetch=FetchType.LAZY, mappedBy="settlementStrategy")
    @Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
    private Set<BillerSettlementStrategy> billerSettlementStrategies = new HashSet<BillerSettlementStrategy>(0);


	public SettlementStrategy() {
	}


    @Override
    public String toString() {
        return "SettlementStrategy{" +
                "status=" + status +
                ", description='" + description + '\'' +
                ", name='" + name + '\'' +
                '}';
    }
}


