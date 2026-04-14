package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.WebProxyBiller;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 4/25/17 1:25 PM
 */
public interface WebProxyBillerRepository extends JpaRepository<WebProxyBiller, String> {

    @Query("select w from WebProxyBiller w where w.code = ?1 ")
    Optional<WebProxyBiller> findOneByCode(String code);

    @Query("select w from WebProxyBiller w where w.url = ?1 ")
    Optional<WebProxyBiller> findOneByUrl(String url);

}
