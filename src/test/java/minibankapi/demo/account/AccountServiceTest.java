package minibankapi.demo.account;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


import java.math.BigDecimal;
import java.util.Optional;

import minibankapi.demo.Exception.InsufficientFundsException;
import minibankapi.demo.Exception.ResourceNotFoundException;
import minibankapi.demo.bussinesslogic.CustomerService;
import minibankapi.demo.entity.Customer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock AccountRepository accounts;
    @Mock AccountTransactionRepository transactions;
    @Mock
    CustomerService customers;
    @InjectMocks AccountService service;

    private Account accountWithBalance(String balance) {
        Account a = new Account("1234567890", new Customer("Test", "t@example.com"), AccountType.SAVINGS);
        a.setBalance(new BigDecimal(balance));
        return a;
    }

    @Test
    void deposit_increasesBalance_andRecordsTransaction() {
        when(accounts.findById(1L)).thenReturn(Optional.of(accountWithBalance("100.00")));

        AccountResponse result = service.deposit(1L, new BigDecimal("50.00"));

        assertEquals(0, new BigDecimal("150.00").compareTo(result.balance()));
        verify(transactions).save(any(AccountTransaction.class));
    }

    @Test
    void withdraw_reducesBalance() {
        when(accounts.findById(1L)).thenReturn(Optional.of(accountWithBalance("100.00")));

        AccountResponse result = service.withdraw(1L, new BigDecimal("30.00"));

        assertEquals(0, new BigDecimal("70.00").compareTo(result.balance()));
    }

    @Test
    void withdraw_exactBalance_leavesZero() {
        when(accounts.findById(1L)).thenReturn(Optional.of(accountWithBalance("100.00")));

        AccountResponse result = service.withdraw(1L, new BigDecimal("100.00"));

        assertEquals(0, BigDecimal.ZERO.compareTo(result.balance()));
    }

    @Test
    void withdraw_moreThanBalance_throws_andSavesNothing() {
        Account account = accountWithBalance("100.00");
        when(accounts.findById(1L)).thenReturn(Optional.of(account));

        assertThrows(InsufficientFundsException.class,
                () -> service.withdraw(1L, new BigDecimal("500.00")));

        assertEquals(0, new BigDecimal("100.00").compareTo(account.getBalance()));
        verify(transactions, never()).save(any());
    }

    @Test
    void unknownAccount_throwsNotFound() {
        when(accounts.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.get(99L));
    }
}