package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.AppGroupRole;
import com.cwg.billsnpay.domain.AppRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  08:53 PM
 * -------------------------------------------------------------
 */
public interface AppGroupRoleRepository extends JpaRepository<AppGroupRole, String> {

	@Query("select u.appRole from AppGroupRole u where u.appGroup.id = ?1")
	List<AppRole> findGroupAssignedRoles(String groupId);


}