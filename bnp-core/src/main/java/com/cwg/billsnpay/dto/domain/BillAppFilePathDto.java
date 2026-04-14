package com.cwg.billsnpay.dto.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 4/27/17 10:49 AM
 */

@Data
@Builder
@AllArgsConstructor
public class BillAppFilePathDto implements java.io.Serializable {

    private String id;

    private String billId;

    private String appFilePathId;

    private Character status;

    @Override
    public String toString() {
        return "BillAppFilePathDto{" +
                "id='" + id + '\'' +
                ", billId='" + billId + '\'' +
                ", appFilePathId='" + appFilePathId + '\'' +
                '}';
    }
}
