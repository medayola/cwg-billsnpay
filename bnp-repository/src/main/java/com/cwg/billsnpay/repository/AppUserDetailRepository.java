package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.AppUserDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  08:53 PM
 * -------------------------------------------------------------
 */
public interface AppUserDetailRepository extends JpaRepository<AppUserDetail, String> {
	@Query("select u from AppUserDetail u left join fetch u.appCountry where u.status !='D' AND u.id = ?1")
	Optional<AppUserDetail> findByUserId(String id);

	Optional<AppUserDetail> findOneByImei(String imei);

	@Query("select u from AppUserDetail u where u.phoneNumber = ?1")
	Optional<AppUserDetail> findOneByPhoneNumber(String phoneNumber);

	@Query("select u from AppUserDetail u where u.phoneNumber = ?1 AND u.imei = ?2")
	Optional<AppUserDetail> findOneByPhoneNoAndImei(String phoneNumber, String imei);

}