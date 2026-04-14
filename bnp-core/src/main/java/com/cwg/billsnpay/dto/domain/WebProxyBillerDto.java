package com.cwg.billsnpay.dto.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 4/25/17 1:02 PM
 */
@Data
@Builder
@AllArgsConstructor
public class WebProxyBillerDto implements Serializable{

    private String id;

    private String url;

    private String description;

    private String code;

    private Character status;

    private String checksum;


    @Override
    public String toString() {
        return "WebProxyBillerDto{" +
                "id='" + id + '\'' +
                ", url='" + url + '\'' +
                ", description='" + description + '\'' +
                ", code='" + code + '\'' +
                ", status=" + status +
                ", checksum='" + checksum + '\'' +
                '}';
    }
}
