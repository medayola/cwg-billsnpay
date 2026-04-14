package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.UserDonorPledge;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  08:53 PM
 * -------------------------------------------------------------
 */
public interface UserDonorPledgeRepository extends JpaRepository<UserDonorPledge, String> {

    @Query("select b from UserDonorPledge b where b.nextGenerateDate <= CURRENT_DATE  and b.status ='N' ")
    Page<UserDonorPledge> getPendingPledges(Pageable pageable);


    @Query("select u from UserDonorPledge u where u.appUser.id = ?1 and u.status = 'N' ")
    List<UserDonorPledge> findPledgesByUserId(String userId);
}