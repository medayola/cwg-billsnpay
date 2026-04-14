package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.AppGroup;
import com.cwg.billsnpay.domain.AppGroupUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  08:53 PM
 * -------------------------------------------------------------
 */
public interface AppGroupUserRepository extends JpaRepository<AppGroupUser, String> {
	@Query("select u.appGroup from AppGroupUser u where u.appUser.id = ?1")
	List<AppGroup> findUserAssignedGroups(String userId);

	@Query("select u from AppGroupUser u where u.appUser.id = ?1 AND  u.appGroup.id = ?2")
	List<AppGroupUser> findAppGroupUserByAppGroupUser(String userId, String groupId);
}