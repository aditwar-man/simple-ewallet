package com.example.ewallet;

import com.example.ewallet.system.EWalletSystem;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class EWalletConcurrencyTest {

    @Autowired
    private EWalletSystem eWalletSystem;

    @Test
    void testConcurrentCredit() throws InterruptedException {
        Long userId = 1L;
        int numThreads = 10;
        int numTransactionsPerThread = 100;
        BigDecimal amount = BigDecimal.ONE;

        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        CountDownLatch latch = new CountDownLatch(numThreads);

        for (int i = 0; i < numThreads; i++) {
            executor.submit(() -> {
                for (int j = 0; j < numTransactionsPerThread; j++) {
                    eWalletSystem.credit(userId, amount);
                }
                latch.countDown();
            });
        }

        latch.await();
        executor.shutdown();

        BigDecimal expected = amount.multiply(BigDecimal.valueOf(numThreads * numTransactionsPerThread));
        assertThat(eWalletSystem.getBalance(userId)).isEqualByComparingTo(expected);
    }
}
