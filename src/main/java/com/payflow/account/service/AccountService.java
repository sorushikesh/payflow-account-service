package com.payflow.account.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.payflow.account.dto.CreateAccountRequest;
import com.payflow.account.exception.AccountNotFoundException;
import com.payflow.account.exception.InsufficientBalanceException;
import com.payflow.account.model.Account;
import com.payflow.account.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;

    public Account createAccount(CreateAccountRequest request) {
        Account account = new Account();
        account.setUserId(request.userId());
        account.setBalance(request.balance());
        account.setCreatedAt(Instant.now());
        return accountRepository.save(account);
    }

    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    public Account getAccount(String id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(id));
    }

    public Account debit(String id, BigDecimal amount) {
        Account account = getAccount(id);
        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException();
        }
        account.setBalance(account.getBalance().subtract(amount));
        return accountRepository.save(account);
    }

    public Account credit(String id, BigDecimal amount) {
        Account account = getAccount(id);
        account.setBalance(account.getBalance().add(amount));
        return accountRepository.save(account);
    }
}
