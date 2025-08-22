package com.github.rishichirchi.account_service.services;

import com.github.rishichirchi.account_service.entity.Account;
import com.github.rishichirchi.account_service.entity.ProcessedTransaction;
import com.github.rishichirchi.account_service.exceptions.InsufficientFundsException;
import com.github.rishichirchi.account_service.repositories.AccountRepository;
import com.github.rishichirchi.account_service.repositories.ProcessedTransactionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final ProcessedTransactionRepository processedTransactionRepository;

    public AccountService(AccountRepository accountRepository, ProcessedTransactionRepository processedTransactionRepository) {
        this.accountRepository = accountRepository;
        this.processedTransactionRepository = processedTransactionRepository;
    }

    // @Transactional ensures that a group of database operations either all succeed
    // or all fail together, maintaining data integrity
    @Transactional
    public Account createAccount(String userId, BigDecimal initialBalance, String currency) {
        Account account = Account.builder()
                .id(UUID.randomUUID().toString())
                .userId(userId)
                .balance(initialBalance)
                .currency(currency)
                .build();
        return accountRepository.save(account);
    }

    @Transactional
    public void processTransaction(String transactionId, String fromAccountId, String toAccountId, BigDecimal amount) {
        processedTransactionRepository.save(new ProcessedTransaction(transactionId, Instant.now()));

        Account fromAccount = accountRepository.findByIdWithLock(fromAccountId)
                .orElseThrow(() -> new RuntimeException("From account not found: " + fromAccountId));
        Account toAccount = accountRepository.findByIdWithLock(toAccountId)
                .orElseThrow(() -> new RuntimeException("To account not found: " + toAccountId));

        if (fromAccount.getBalance().compareTo(amount) < 0) {
           throw new InsufficientFundsException("Insufficient funds for account: " + fromAccountId);
        }

        fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
        toAccount.setBalance(toAccount.getBalance().add(amount));

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);
    }


    public Optional<Account> getAccountById(String accountId) {
        return accountRepository.findById(accountId);
    }

    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    @Transactional
    public Account updateBalance(String accountId, BigDecimal newBalance) {
        Account account = accountRepository.findByIdWithLock(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found: " + accountId));

        account.setBalance(newBalance);
        return accountRepository.save(account);
    }

    @Transactional
    public boolean debitAccount(String accountId, BigDecimal amount) {
        Account account = accountRepository.findByIdWithLock(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found: " + accountId));

        if (account.getBalance().compareTo(amount) >= 0) {
            account.setBalance(account.getBalance().subtract(amount));
            accountRepository.save(account);
            return true;
        }
        return false;
    }

    @Transactional
    public void creditAccount(String accountId, BigDecimal amount) {
        Account account = accountRepository.findByIdWithLock(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found: " + accountId));

        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);
    }

    public BigDecimal getBalance(String accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found: " + accountId));
        return account.getBalance();
    }

    @Transactional
    public void deleteAccount(String accountId) {
        if (!accountRepository.existsById(accountId)) {
            throw new RuntimeException("Account not found: " + accountId);
        }
        accountRepository.deleteById(accountId);
    }
}
