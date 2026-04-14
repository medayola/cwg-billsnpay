package com.cwg.billsnpay.service.gen;

import com.cwg.billsnpay.domain.WebProxyBiller;
import com.cwg.billsnpay.dto.domain.WebProxyBillerDto;
import com.cwg.billsnpay.repository.WebProxyBillerRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 4/25/17 1:31 PM
 */

@Transactional
public interface WebProxyBillerService extends AbstractService<WebProxyBiller, String> {

    WebProxyBillerRepository getRepository();

    WebProxyBiller getNewWithDefaults();


    WebProxyBillerDto entity2DTO(WebProxyBiller entity);

    Collection<WebProxyBillerDto> entities2DTOs(Collection<WebProxyBiller> entities);

    WebProxyBiller dto2Entity(WebProxyBillerDto dto);

    Collection<WebProxyBiller> dtos2Entities(Collection<WebProxyBillerDto> dtos);


}
