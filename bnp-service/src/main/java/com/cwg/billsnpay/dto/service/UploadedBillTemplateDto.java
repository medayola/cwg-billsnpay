package com.cwg.billsnpay.dto.service;

import com.cwg.billsnpay.domain.Bill;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 24, 2016  7:58 AM
 * -------------------------------------------------------------
 */
@Data
@Builder
@AllArgsConstructor
public class UploadedBillTemplateDto implements Serializable {

	private boolean fileUploadValid;
	private long errorCount;
	private long uploadedBillTrnxCount;
	private List<UploadedFileRowDto> uploadedFileRowDtos;
	private Bill bill;

}
