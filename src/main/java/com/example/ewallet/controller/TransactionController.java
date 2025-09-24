package com.example.ewallet.controller;

import com.example.ewallet.model.WalletTransaction;
import com.example.ewallet.service.EWalletService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    private static final Logger log = LoggerFactory.getLogger(TransactionController.class);
    private final EWalletService eWalletService;

    public TransactionController(EWalletService eWalletService) {
        this.eWalletService = eWalletService;
    }

    @PostMapping("/credit")
    public ResponseEntity<?> credit(@RequestBody Map<String, Object> req) {
        try {
            Long userId = Long.valueOf(req.get("user_id").toString());
            BigDecimal amount = new BigDecimal(req.get("amount").toString());
            WalletTransaction tx = eWalletService.credit(userId, amount);
            BigDecimal newBalance = eWalletService.getBalance(userId);
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "transaction_id", tx.getId(),
                    "new_balance", newBalance
            ));
        } catch (Exception e) {
            log.warn("Credit failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "error",
                    "message", e.getMessage()
            ));
        }
    }

    @PostMapping("/debit")
    public ResponseEntity<?> debit(@RequestBody Map<String, Object> req) {
        try {
            Long userId = Long.valueOf(req.get("user_id").toString());
            BigDecimal amount = new BigDecimal(req.get("amount").toString());
            WalletTransaction tx = eWalletService.debit(userId, amount);
            BigDecimal newBalance = eWalletService.getBalance(userId);
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "transaction_id", tx.getId(),
                    "new_balance", newBalance
            ));
        } catch (Exception e) {
            log.warn("Debit failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "error",
                    "message", e.getMessage()
            ));
        }
    }
}
