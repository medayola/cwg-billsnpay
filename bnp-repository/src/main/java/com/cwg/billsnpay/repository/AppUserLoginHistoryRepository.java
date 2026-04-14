package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.AppUserLoginHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  08:53 PM
 * -------------------------------------------------------------
 */
public interface AppUserLoginHistoryRepository extends JpaRepository<AppUserLoginHistory, String> {

	@Query("select p from AppUserLoginHistory p where p.loginSuccessful = true " +
			"AND p.appUser.id = ?1 order by p.loginTime desc")
	Collection<AppUserLoginHistory> findByAppUserIdAndLoginSuccessful(String userId);
}