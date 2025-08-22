package com.github.rishichirchi.account_service.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.github.rishichirchi.account_service.entity.Account;

import jakarta.persistence.LockModeType;
import org.springframework.lang.NonNull;

public interface AccountRepository extends JpaRepository<Account, String> {

    // Regular findById without locking (for read operations)
    @Override
    @NonNull
    Optional<Account> findById(@NonNull String id);
    
    // Locked findById for write operations (transactions)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Account a WHERE a.id = :id")
    Optional<Account> findByIdWithLock(@Param("id") String id);
}
