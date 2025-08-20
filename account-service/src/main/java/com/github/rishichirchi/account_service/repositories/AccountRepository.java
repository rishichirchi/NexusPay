package com.github.rishichirchi.account_service.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.github.rishichirchi.account_service.entity.Account;

public interface AccountRepository extends JpaRepository<Account, String> {

}
