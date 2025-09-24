package com.example.ewallet.system;

import com.example.ewallet.model.User;
import com.example.ewallet.model.WalletTransaction;
import com.example.ewallet.repository.TransactionRepository;
import com.example.ewallet.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

@Component
public class EWalletSystem {
    private static final Logger log = LoggerFactory.getLogger(EWalletSystem.class);

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    // per-user locks to avoid global contention
    private final Map<Long, ReentrantLock> userLocks = new ConcurrentHashMap<>();

    public EWalletSystem(UserRepository userRepository, TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
    }

    private ReentrantLock lockFor(Long userId) {
        return userLocks.computeIfAbsent(userId, k -> new ReentrantLock());
    }

    @Transactional
    public WalletTransaction credit(Long userId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Invalid amount");
        }
        ReentrantLock lock = lockFor(userId);
        lock.lock();
        try {
            User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
            BigDecimal before = user.getBalance();
            BigDecimal after = before.add(amount);
            user.setBalance(after);
            userRepository.save(user);

            WalletTransaction tx = new WalletTransaction();
            tx.setUserId(userId);
            tx.setAmount(amount);
            tx.setType("credit");
            transactionRepository.save(tx);

            log.debug("Credit: userId={}, amount={}, before={}, after={}, txId={}", userId, amount, before, after, tx.getId());
            return tx;
        } finally {
            lock.unlock();
        }
    }

    @Transactional
    public WalletTransaction debit(Long userId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Invalid amount");
        }
        ReentrantLock lock = lockFor(userId);
        lock.lock();
        try {
            User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
            BigDecimal before = user.getBalance();
            if (before.compareTo(amount) < 0) {
                throw new IllegalStateException("Insufficient funds");
            }
            BigDecimal after = before.subtract(amount);
            user.setBalance(after);
            userRepository.save(user);

            WalletTransaction tx = new WalletTransaction();
            tx.setUserId(userId);
            tx.setAmount(amount);
            tx.setType("debit");
            transactionRepository.save(tx);

            log.debug("Debit: userId={}, amount={}, before={}, after={}, txId={}", userId, amount, before, after, tx.getId());
            return tx;
        } finally {
            lock.unlock();
        }
    }

    public BigDecimal getBalance(Long userId) {
        return userRepository.findById(userId).map(User::getBalance).orElse(BigDecimal.ZERO);
    }
}
