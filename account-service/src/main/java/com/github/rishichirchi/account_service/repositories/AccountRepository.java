package com.github.rishichirchi.account_service.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import com.github.rishichirchi.account_service.entity.Account;

import jakarta.persistence.LockModeType;
import org.springframework.lang.NonNull;

public interface AccountRepository extends JpaRepository<Account, String> {

    @Override
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Account> findById(@NonNull String id);
}
