package com.citibank.minibank.dto;

import com.citibank.minibank.entity.Transaction;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class TransactionMapper {

    public TransactionDto toDto(Transaction transaction) {
        if (transaction == null) return null;

        TransactionDto dto = new TransactionDto();
        dto.setTransactionId(transaction.getTransactionId());
        dto.setTransactionType(transaction.getTransactionType());
        dto.setAmount(transaction.getAmount());
        dto.setDescription(transaction.getDescription());
        dto.setTransactionDate(transaction.getTransactionDate());
        dto.setReferenceNumber(transaction.getReferenceNumber());
        dto.setAccountId(transaction.getAccountId());
        dto.setToAccountId(transaction.getToAccountId());
        // Note: Account details like accountNumber will need to be set by service layer if needed

        return dto;
    }

    public Transaction toEntity(TransactionDto dto) {
        if (dto == null) return null;

        Transaction transaction = new Transaction();
        transaction.setTransactionId(dto.getTransactionId());
        transaction.setTransactionType(dto.getTransactionType());
        transaction.setAmount(dto.getAmount());
        transaction.setDescription(dto.getDescription());
        transaction.setTransactionDate(dto.getTransactionDate());
        transaction.setReferenceNumber(dto.getReferenceNumber());
        transaction.setAccountId(dto.getAccountId());
        transaction.setToAccountId(dto.getToAccountId());

        return transaction;
    }

    public List<TransactionDto> toDtoList(List<Transaction> transactions) {
        return transactions.stream()
            .map(this::toDto)
            .collect(Collectors.toList());
    }
}
