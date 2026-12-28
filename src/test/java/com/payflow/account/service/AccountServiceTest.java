package com.payflow.account.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import com.payflow.account.dto.CreateAccountRequest;
import com.payflow.account.exception.AccountNotFoundException;
import com.payflow.account.exception.InsufficientBalanceException;
import com.payflow.account.model.Account;
import com.payflow.account.repository.AccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountService accountService;

    @Test
    void createsAccount() {
        when(accountRepository.save(any(Account.class))).thenAnswer(call -> call.getArgument(0));

        Account account = accountService.createAccount(
                new CreateAccountRequest("user-id", new BigDecimal("1000")));

        assertEquals("user-id", account.getUserId());
        assertEquals(new BigDecimal("1000"), account.getBalance());
        assertNotNull(account.getCreatedAt());
    }

    @Test
    void debitsAccount() {
        Account account = accountWithBalance("1000");
        when(accountRepository.findById("account-id")).thenReturn(Optional.of(account));

        accountService.debit("account-id", new BigDecimal("200"));

        assertEquals(new BigDecimal("800"), account.getBalance());
        verify(accountRepository).save(account);
    }

    @Test
    void creditsAccount() {
        Account account = accountWithBalance("1000");
        when(accountRepository.findById("account-id")).thenReturn(Optional.of(account));

        accountService.credit("account-id", new BigDecimal("200"));

        assertEquals(new BigDecimal("1200"), account.getBalance());
        verify(accountRepository).save(account);
    }

    @Test
    void debitThrowsWhenBalanceIsTooLow() {
        Account account = accountWithBalance("100");
        when(accountRepository.findById("account-id")).thenReturn(Optional.of(account));

        assertThrows(InsufficientBalanceException.class,
                () -> accountService.debit("account-id", new BigDecimal("200")));

        verify(accountRepository, never()).save(any());
    }

    @Test
    void throwsWhenAccountNotFound() {
        when(accountRepository.findById("missing-id")).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () -> accountService.getAccount("missing-id"));
    }

    private Account accountWithBalance(String balance) {
        Account account = new Account();
        account.setId("account-id");
        account.setBalance(new BigDecimal(balance));
        return account;
    }
}
