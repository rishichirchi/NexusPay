package com.github.rishichirchi.account_service.controllers;

import com.github.rishichirchi.account_service.dto.AccountRequest;
import com.github.rishichirchi.account_service.entity.Account;
import com.github.rishichirchi.account_service.services.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class ApiController {
    
    private final AccountService accountService;
    
    public ApiController(AccountService accountService) {
        this.accountService = accountService;
    }
    
    @PostMapping("/accounts")
    public ResponseEntity<Account> createAccount(@RequestBody AccountRequest accountRequest) {
        try {
            Account account = accountService.createAccount(
                    accountRequest.getUserId(),
                    accountRequest.getInitialBalance(),
                    accountRequest.getCurrency()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(account);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @GetMapping("/accounts/{id}")
    public ResponseEntity<Account> getAccount(@PathVariable String id) {
        Optional<Account> account = accountService.getAccountById(id);
        if (account.isPresent()) {
            return ResponseEntity.ok(account.get());
        }
        return ResponseEntity.notFound().build();
    }
    
    /**
     * Get all accounts
     */
    @GetMapping("/accounts")
    public ResponseEntity<List<Account>> getAllAccounts() {
        List<Account> accounts = accountService.getAllAccounts();
        return ResponseEntity.ok(accounts);
    }
    
    /**
     * Get account balance
     */
    @GetMapping("/accounts/{id}/balance")
    public ResponseEntity<BigDecimal> getBalance(@PathVariable String id) {
        try {
            BigDecimal balance = accountService.getBalance(id);
            return ResponseEntity.ok(balance);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Update account balance
     */
    @PutMapping("/accounts/{id}/balance")
    public ResponseEntity<Account> updateBalance(
            @PathVariable String id,
            @RequestParam BigDecimal newBalance) {
        try {
            Account updatedAccount = accountService.updateBalance(id, newBalance);
            return ResponseEntity.ok(updatedAccount);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Debit from account
     */
    @PostMapping("/accounts/{id}/debit")
    public ResponseEntity<String> debitAccount(
            @PathVariable String id,
            @RequestParam BigDecimal amount) {
        try {
            boolean success = accountService.debitAccount(id, amount);
            if (success) {
                return ResponseEntity.ok("Debit successful");
            } else {
                return ResponseEntity.badRequest().body("Insufficient funds");
            }
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Account not found");
        }
    }
    
    /**
     * Credit to account
     */
    @PostMapping("/accounts/{id}/credit")
    public ResponseEntity<String> creditAccount(
            @PathVariable String id,
            @RequestParam BigDecimal amount) {
        try {
            accountService.creditAccount(id, amount);
            return ResponseEntity.ok("Credit successful");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Account not found");
        }
    }
    
    /**
     * Delete account
     */
    @DeleteMapping("/accounts/{id}")
    public ResponseEntity<String> deleteAccount(@PathVariable String id) {
        try {
            accountService.deleteAccount(id);
            return ResponseEntity.ok("Account deleted successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Account not found");
        }
    }
}
