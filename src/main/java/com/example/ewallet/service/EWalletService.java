package com.example.ewallet.service;

import com.example.ewallet.model.WalletTransaction;
import com.example.ewallet.system.EWalletSystem;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class EWalletService {
    private final EWalletSystem eWalletSystem;

    public EWalletService(EWalletSystem eWalletSystem) {
        this.eWalletSystem = eWalletSystem;
    }

    public WalletTransaction credit(Long userId, BigDecimal amount) {
        return eWalletSystem.credit(userId, amount);
    }

    public WalletTransaction debit(Long userId, BigDecimal amount) {
        return eWalletSystem.debit(userId, amount);
    }

    public BigDecimal getBalance(Long userId) {
        return eWalletSystem.getBalance(userId);
    }
}
