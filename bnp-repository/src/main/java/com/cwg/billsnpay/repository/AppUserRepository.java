package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  08:53 PM
 * -------------------------------------------------------------
 */
public interface AppUserRepository extends JpaRepository<AppUser, String> {

	@Query("select p from AppUser p where p.email = ?1")
	AppUser findByUserName2(String userName);


	/**
	 * find by user type exclude the user system
	 * @param userType
	 * @return
     */
	@Query("select a from AppUser a where a.appUserDetail.appUserType.id = ?1 and  a.status != 'D' " +
			"and a.email != 'admin@billsnpay.com' ")
	List<AppUser> findUserByUserType(String userType);

	@Query("select a.appUser from AppGroupUser a where a.appGroup in (select g.appGroup from AppGroupRole g " +
			" where g.appRole.name = ?1 ) ")
	List<AppUser> findUsersByRole(String role);

	@Query("select au from AppUser au where au.status !='D' AND au.appUserDetail.phoneNumber = ?1")
	AppUser findByPhoneNumber(String phoneNumber);


	@Query("select au from AppUser au where au.status !='D' AND au.appUserDetail.phoneNumber = ?1 or au.email = ?1")
	AppUser findByEmailOrPhoneNumber(String phoneNumber);

	@Query("select u from AppUser u where u.status !='D' AND (u.appUserDetail.phoneNumber = ?1 or u.email = ?2)")
	AppUser findByEmailOrPhoneNumber(String phoneNumber, String email);

	@Query("select u from AppUser u where u.status !='D' AND (u.appUserDetail.phoneNumber = ?1 or u.email = ?2)")
	List<AppUser> findUsersByEmailOrPhoneNumber(String phoneNumber, String email);

	@Query("select u from AppUser u left join fetch u.appUserDetail where u.status !='D' AND u.email = ?1")
	Optional<AppUser> findOneByEmail(String email);

	@Query("select u from AppUser u where u.status !='D' " +
			"AND ( u.email = ?1 or u.appUserDetail.phoneNumber = ?2)  ")
	Optional<AppUser> findOneByEmailOrPhoneNumber(String email, String phoneNumber);

	@Query("select u from AppUser u where u.status !='D' " +
			"AND (u.appUserDetail.phoneNumber = ?2)  ")
	Optional<AppUser> findOneByPhoneNumber(String phoneNumber);


	@Query("select u from AppUser u where u.status !='D' AND u.uniqueUserCode = ?1")
	Optional<AppUser> findOneByUniqueCode(String uniqueCode);

}