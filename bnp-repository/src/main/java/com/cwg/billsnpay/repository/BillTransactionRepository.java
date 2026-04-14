package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.Bill;
import com.cwg.billsnpay.domain.BillTransaction;
import com.cwg.billsnpay.domain.Biller;
import com.cwg.billsnpay.domain.UploadBatch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  08:53 PM
 * -------------------------------------------------------------
 */
public interface BillTransactionRepository extends JpaRepository<BillTransaction, String> {

/*	@Query("select bt from BillTransaction bt left join fetch bt.bill b left join " +
			"fetch b.billItems where bt.status !='D' AND bt.billReference = ?1")
	Optional<BillTransaction> findByBillReference(String billReference);*/

	@Query("select bt from BillTransaction bt where bt.billReference = ?1")
	Optional<BillTransaction> findBillTransactionByBillReference(String billReference);

	@Query("select b from BillTransaction  b where b.paymentStatus.id = '2DB901E5533A40CD90153E3CE93CAD1F' and b.status <> 'D' " +
			"and b.externalServiceRequestFlag = true and b.externalServiceResponseStatus = false and " +
			"b.bill.biller = ?1 ")
	List<BillTransaction> findAllPaidUnfufilledServiceRequests(Biller biller);

	@Query("select count(x) from BillTransaction x where x.status != 'D' and x.uploadBatch = ?1 ")
	int getCountBillTransactionsByUploadBatch(UploadBatch uploadBatch);

	@Query("select b from BillTransaction b where b.status != 'D' and b.uploadBatch.id = ?1 ")
	List<BillTransaction> findByUploadBatchId(String uploadBatchId);

	@Query("select bt from BillTransaction bt where bt.status !='D' and bt.paymentStatus.id = ?1 " +
			"and bt not in (select n.billTransaction from NotificationJob n) ")
	Page<BillTransaction>
	findBillTransactionsWithoutScheduledNotifications(Pageable pageable, String paymentStatus);


	@Query("select count(x) from BillTransaction  x where x.createdDate between ?1 and ?2")
	int getBillsCreatedInRange(ZonedDateTime startTime, ZonedDateTime endTime);


	@Query("select bt from BillTransaction bt where bt.status !='D' and bt.paymentStatus.id = ?2 ")
	Page<BillTransaction> findTransactionsByStatus(Pageable pageable, String paymentStatus);


	@Query("select bt from BillTransaction bt " +
			"where bt.bill.biller = ?1 and bt.status != 'D'")
	Optional<BillTransaction> findBillTransactionByBiller(String biller);



	@Query("select bt from BillTransaction bt " +
			"left join fetch bt.bill b " +
			"left join fetch b.billItems " +
			"where bt.status !='D' AND bt.appUser.id = ?1")
	Collection<BillTransaction> findBillTransactionsForUser(String userId);


	//currentDate > expiryDate
	@Query("select count(bt.id) from BillTransaction bt " +
			"where bt.status !='D' AND bt.appUser.id = :userId and :currentDate > bt.expiredDate")
	long findOverDueTransactionsForUser(@Param("userId") String userId,
	                                    @Param("currentDate") ZonedDateTime currentDate);

	//between due date and expiry date
	@Query("select count(bt.id) from BillTransaction bt " +
			"where bt.status !='D' AND bt.appUser.id = :userId " +
			"and :currentDate BETWEEN bt.dueDate and bt.expiredDate")
	long findUpcomingTransactionsForUser(@Param("userId") String userId,
	                                     @Param("currentDate") ZonedDateTime currentDate);

	//start date and due date
	@Query("select count(bt.id) from BillTransaction bt " +
			"where bt.status !='D' AND bt.appUser.id = :userId " +
			"and :currentDate BETWEEN bt.issueDate and bt.dueDate")
	long findNewTransactionsForUser(@Param("userId") String userId,
	                                @Param("currentDate") ZonedDateTime currentDate);

	@Query("select bt from BillTransaction bt where bt.paymentStatus.id = ?1 ")
	Optional<List<BillTransaction>> findAllBillTransactionByStatus(String billTransactionStatusId);

	@Query("select bt from BillTransaction bt where bt.paymentStatus.id = ?2 and " +
			"bt.bill.id = ?1 ")
	List<BillTransaction> findAllBillTransactionByStatusAndBill(String billId,
																String paymentStatus);

	@Query("select bt from BillTransaction bt " +
			"where bt.status !='D' AND bt.paymentStatus.id = ?2 AND" +
			" (bt.billReference like CONCAT(?1, '%') or " +
			"bt.memberUniqueNumber like CONCAT(?1, '%') )")
	Optional<List<BillTransaction>>
	searchForTransactionByReferenceId(String referenceId, String paymentStatusId);

	@Query("select b from BillTransaction b where b.memberUniqueNumber = ?1 ")
	Optional<List<BillTransaction>> findByMemberId(String memberId);

	@Query("select bt.bill from BillTransaction bt " +
			"where bt.status !='D' AND bt.id = ?1")
	Optional<Bill> findByBillWithTransactionId(String billTransactionId);

	@Query("select bt from BillTransaction bt " +
				"where bt.appUser.id = ?1 and " +
			"bt.paymentStatus.id = ?2 and bt.status !='D' ")
	Optional<List<BillTransaction>> findByPaidBillWithUserId(String userId, String paymentStatusId);

	@Query("select count(bt) from BillTransaction bt " +
				"where bt.bill.biller.id = ?1 and " +
			"bt.paymentStatus.id = ?2 and bt.status !='D' ")
	Optional<Long> findByBillCountWithBillerId(String billerId, String paymentStatusId);

	@Query("select sum(bt.amountPayable) from BillTransaction bt " +
				"where bt.bill.biller.id = ?1 and " +
			"bt.paymentStatus.id = ?2 and bt.status !='D' ")
	Optional<BigDecimal> findPendingTransactionVolumeWithBillerId(String billerId, String paymentStatusId);

	@Query("select bt from BillTransaction bt " +
			"where bt.bill.biller.id = ?1 and " +
			"bt.paymentStatus.id = ?2 and bt.status != 'D' ")
	Optional<List<BillTransaction>> findAllBillTransactionWithBillerId(String billerId, String paymentStatusId);

	@Query("select bt from BillTransaction bt where bt.bill.id = ?1 and bt.paymentStatus.id = ?2 " +
			"and bt.status <> 'D' ")
	List<BillTransaction> findAllBillTransactionByBillId(String billId, String paymentStatusId);

	@Query("select bt from BillTransaction bt " +
			"where bt.status = 'D' ")
	Optional<List<BillTransaction>> findAllCancelledBillTransaction();

}