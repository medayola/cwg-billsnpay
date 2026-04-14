package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.Bill;
import com.cwg.billsnpay.domain.Biller;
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
public interface BillRepository extends JpaRepository<Bill, String> {

	@Query("select b from Bill b where b.status !='D' AND UPPER(b.name) = ?1 AND b.biller.id = ?2 and " +
			"b.hiddenBillFlag = false ")
	Optional<Bill> findBillByBillName(String billName, String billerId);

	@Query("select b from Bill b where b.status !='D' AND b.biller = ?1 and b.hiddenBillFlag = false ")
	Optional<List<Bill>> findBillByBillerId(Biller billerId);

	@Query("select b from Bill b where b.status !='D' AND b.biller.id = ?1 and b.hiddenBillFlag = false " )
	Optional<List<Bill>> findBillByBillerId(String billerId);

	@Query("select b from Bill b left join fetch b.billType where b.status !='D' AND b.id = ?1 " +
			"and b.hiddenBillFlag = false ")
	Optional<Bill> findBillByBillTypeRef(String id);

	@Query("select b from Bill b where b.biller.billerType.id = ?1 and b.status != 'D' and " +
			"b.hiddenBillFlag = false  ")
	List<Bill> findAllBillsByBillerType(String billerType);
}