package com.example.ewallet.repository;

import com.example.ewallet.model.WalletTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<WalletTransaction, Long> {
}
