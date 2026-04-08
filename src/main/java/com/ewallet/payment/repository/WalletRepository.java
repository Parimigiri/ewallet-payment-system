package com.ewallet.payment.repository;

import com.ewallet.payment.entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WalletRepository extends JpaRepository<Wallet, Long> {

    // Fetch all wallets that belong to a given customer
    List<Wallet> findByCustomer_CustomerId(Long customerId);
}
