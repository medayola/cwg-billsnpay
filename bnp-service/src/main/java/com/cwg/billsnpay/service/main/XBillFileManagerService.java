package com.cwg.billsnpay.service.main;

import com.cwg.billsnpay.domain.Bill;
import com.cwg.billsnpay.dto.service.UploadedBillTemplateDto;

import javax.validation.constraints.NotNull;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 23, 2016  4:18 AM
 * -------------------------------------------------------------
 */
public interface XBillFileManagerService {

	UploadedBillTemplateDto uploadBillTemplate(Bill bill, InputStream fileInputStream) throws IOException;

	File downloadBillTemplate(@NotNull Bill bill) throws IOException;
}
