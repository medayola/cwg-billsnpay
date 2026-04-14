package com.cwg.billsnpay.repository;

import com.cwg.billsnpay.domain.AppUser;
import com.cwg.billsnpay.domain.AppUserAddress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  08:53 PM
 * -------------------------------------------------------------
 */
public interface AppUserAddressRepository extends JpaRepository<AppUserAddress, String> {

    Optional<List<AppUserAddress>> findByAppUser(final AppUser appUser);
}