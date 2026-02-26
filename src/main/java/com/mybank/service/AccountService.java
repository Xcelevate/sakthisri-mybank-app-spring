package com.mybank.service;

import com.mybank.entities.Account;
import com.mybank.entities.Transaction;
import com.mybank.entities.TransactionType;
import com.mybank.repositories.AccountRepository;
import com.mybank.exception.AccountNotFoundException;
import com.mybank.exception.InsufficientFundsException;
import com.mybank.exception.SameAccountTransferException;
import com.mybank.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionService transactionService;

    public Account createAccount(Account account) {
        if (account.getBalance().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative");
        }
        Account saved = accountRepository.save(account);
        System.out.println("Account Created - ID: " + saved.getAccountId());
        return saved;
    }

    public List<Account> findMyAccounts(Long userId) {
        return accountRepository.findByUserId(userId);
    }



    public BigDecimal checkBalance(Long accountId) {
        Optional<Account> accountOpt = accountRepository.findById(accountId);
        if (!accountOpt.isPresent()) {
            throw new AccountNotFoundException(accountId);
        }
        Account account = accountOpt.get();
        System.out.println("Balance for Account ID " + accountId);
        return account.getBalance();
    }

    public Account deposit(Long accountId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }

        Optional<Account> accountOpt = accountRepository.findById(accountId);
        if (!accountOpt.isPresent()) {
            throw new AccountNotFoundException(accountId);
        }

        Account account = accountOpt.get();
        BigDecimal oldBalance = account.getBalance();
        account.setBalance(account.getBalance().add(amount));
        Account updated = accountRepository.save(account);
        Transaction depositTx = new Transaction();
        depositTx.setAmount(amount);
        depositTx.setType(TransactionType.DEPOSIT);
        depositTx.setDescription("Cash deposit to account");
        depositTx.setFromAccountId(accountId);
        depositTx.setToAccountId(null);
        transactionService.createTransaction(depositTx);

        System.out.println("DEPOSIT: Account ID " + accountId +
                " | Deposited: " + amount +
                " | Old: " + oldBalance +
                " | New: " + updated.getBalance());
        return updated;
    }

    public Account withdraw(Long accountId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdraw amount must be positive");
        }

        Optional<Account> accountOpt = accountRepository.findById(accountId);
        if (!accountOpt.isPresent()) {
            throw new AccountNotFoundException(accountId);
        }

        Account account = accountOpt.get();
        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException(account.getBalance(), amount);
        }

        BigDecimal oldBalance = account.getBalance();
        account.setBalance(account.getBalance().subtract(amount));
        Account updated = accountRepository.save(account);

        Transaction withdrawTx = new Transaction();
        withdrawTx.setAmount(amount);
        withdrawTx.setType(TransactionType.WITHDRAWAL);
        withdrawTx.setDescription("Cash withdrawal from account");
        withdrawTx.setFromAccountId(accountId);
        withdrawTx.setToAccountId(null);
        transactionService.createTransaction(withdrawTx);

        System.out.println("WITHDRAWAL: Account ID " + accountId +
                " | Withdrawn: " + amount +
                " | Old: " + oldBalance +
                " | New: " + updated.getBalance());
        return updated;
    }

    @Transactional
    public void transfer(Long fromAccountId, Long toAccountId, BigDecimal amount) {
        if (fromAccountId.equals(toAccountId)) {
            throw new SameAccountTransferException();
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive");
        }

        Optional<Account> fromOpt = accountRepository.findById(fromAccountId);
        Optional<Account> toOpt = accountRepository.findById(toAccountId);
        if (!fromOpt.isPresent()) {
            throw new AccountNotFoundException(fromAccountId);
        }
        if (!toOpt.isPresent()) {
            throw new AccountNotFoundException(toAccountId);
        }

        Account fromAccount = fromOpt.get();
        Account toAccount = toOpt.get();

        if (fromAccount.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException(fromAccount.getBalance(), amount);
        }

        BigDecimal fromOldBalance = fromAccount.getBalance();
        BigDecimal toOldBalance = toAccount.getBalance();

        fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
        toAccount.setBalance(toAccount.getBalance().add(amount));

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        Transaction fromTx = new Transaction();
        fromTx.setAmount(amount);
        fromTx.setType(TransactionType.TRANSFER);
        fromTx.setDescription("Transfer to Account ID: " + toAccountId);
        fromTx.setFromAccountId(fromAccountId);
        fromTx.setToAccountId(toAccountId);
        transactionService.createTransaction(fromTx);

        Transaction toTx = new Transaction();
        toTx.setAmount(amount);
        toTx.setType(TransactionType.TRANSFER);
        toTx.setDescription("Transfer from Account ID: " + fromAccountId);
        toTx.setFromAccountId(toAccountId);
        toTx.setToAccountId(fromAccountId);
        transactionService.createTransaction(toTx);

        System.out.println("TRANSFER:");
        System.out.println("   From Account " + fromAccountId + " | Old: " + fromOldBalance + " | New: " + fromAccount.getBalance());
        System.out.println("   To Account " + toAccountId + " | Old: " + toOldBalance + " | New: " + toAccount.getBalance());
        System.out.println("   Amount Transferred: " + amount);
    }
}
