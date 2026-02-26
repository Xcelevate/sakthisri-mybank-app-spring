package com.mybank.service;

import com.mybank.entities.Transaction;
import com.mybank.repositories.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TransactionService {
    @Autowired
    private TransactionRepository transactionRepository;

    public Transaction createTransaction(Transaction transaction) {
        Transaction saved = transactionRepository.save(transaction);
        System.out.println("Transaction Created - ID: " + saved.getId() +
                ", Amount: " + saved.getAmount() +
                ", Type: " + saved.getType());
        return saved;
    }

    public List<Transaction> getTransactions(Long accountId) {
        List<Transaction> transactions = transactionRepository.findByFromAccountIdOrToAccountId(accountId, accountId);


        System.out.println("\nTRANSACTION HISTORY FOR ACCOUNT " + accountId );
        System.out.println("ID  | Type      | Amount  | Date       | Description");

        if (transactions.isEmpty()) {
            System.out.println("No transactions found");
        } else {
            for (Transaction tx : transactions) {
                String date = tx.getTransactionDate() != null ?
                        tx.getTransactionDate().toLocalDate().toString() : "N/A";
                System.out.printf("%-3d | %-9s | ₹%-7s | %-10s | %s%n",
                        tx.getId(),
                        tx.getType(),
                        tx.getAmount(),
                        date,
                        tx.getDescription()
                );
            }
            System.out.println("Total: " + transactions.size() + " transactions");
        }
        System.out.println();

        return transactions;
    }

}
