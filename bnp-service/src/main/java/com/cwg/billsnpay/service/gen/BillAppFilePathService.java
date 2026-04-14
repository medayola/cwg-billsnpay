package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.BillAppFilePath;
import com.cwg.billsnpay.dto.domain.BillAppFilePathDto;
import com.cwg.billsnpay.repository.BillAppFilePathRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 4/25/17 1:31 PM
 */

@Transactional
public interface BillAppFilePathService extends AbstractService<BillAppFilePath, String> {

    BillAppFilePathRepository getRepository();

    BillAppFilePathDto entity2DTO(BillAppFilePath entity);

    Collection<BillAppFilePathDto> entities2DTOs(Collection<BillAppFilePath> entities);

    BillAppFilePath dto2Entity(BillAppFilePathDto dto);

    Collection<BillAppFilePath> dtos2Entities(Collection<BillAppFilePathDto> dtos);


}
