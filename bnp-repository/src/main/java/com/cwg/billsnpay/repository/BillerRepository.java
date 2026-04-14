package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.Biller;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  08:53 PM
 * -------------------------------------------------------------
 */
public interface BillerRepository extends JpaRepository<Biller, String> {

	@Query("select b from Biller b where b.appUser.id=?1")
	Optional<Biller> findBillerByUserId(String userId);

	@Query("select b from Biller b where b.status <> 'D'")
	List<Biller> findAll();

	@Query("select b.shortName from Biller b where b.status <> 'D' and b.shortName IS NOT NULL ")
	List<String> findBillerShortCodes();

	//find biller by their shortcode
	Optional<Biller> findOneByShortName(String shortName);

	@Query("select b from Biller b where b.billerType.id = ?1 and b.status !='D' ")
	List<Biller> findBillerByType(String billerTypeId);

	@Query("select count(x) from Biller x where x.createdDate < ?1")
	int getNumberOfBillersCreatedBefore(ZonedDateTime endDate);

	@Query("select s.biller from BillerSettlementStrategy s " +
			"where s.settlementStrategy.id = ?1 and s.biller.verified = true ")
	List<Biller> findBillersBySettlementStrategy(String settlementStrategyId);

	//legacy query to get all billers who dont have a settlement strategy
	@Query("select b from Biller b where b not in (select n.biller from BillerSettlementStrategy n ) ")
	List<Biller> findBillersWithoutSettlementStrategy();

}