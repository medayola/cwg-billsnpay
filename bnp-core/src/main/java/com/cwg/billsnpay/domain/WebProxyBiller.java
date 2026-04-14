package com.cwg.billsnpay.domain;

import com.cwg.billsnpay.domain.xtras.AbstractBaseEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 4/25/17 1:02 PM
 */

@Entity
@Table(name="ps_web_proxy_biller")
@Data
@Builder
@AllArgsConstructor
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class WebProxyBiller extends AbstractBaseEntity implements java.io.Serializable {

    @Column(name="url")
    private String url;

    @Column(name="description")
    private String description;

    @Column(name="code")
    private String code;

    @Column(name="status", length=1)
    private Character status;

    @Column(name="checksum")
    private String checksum;

    public WebProxyBiller(){}

    @Override
    public String toString() {
        return "WebProxyBiller{" +
                "url='" + url + '\'' +
                ", description='" + description + '\'' +
                ", code='" + code + '\'' +
                ", status=" + status +
                ", checksum='" + checksum + '\'' +
                '}';
    }
}
