package com.citibank.minibank.dto;

import com.citibank.minibank.entity.Account;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class AccountMapper {

    public AccountDto toDto(Account account) {
        if (account == null) return null;

        AccountDto dto = new AccountDto();
        dto.setAccountId(account.getAccountId());
        dto.setAccountNumber(account.getAccountNumber());
        dto.setAccountType(account.getAccountType());
        dto.setBalance(account.getBalance());
        dto.setCreatedAt(account.getCreatedAt());
        dto.setUpdatedAt(account.getUpdatedAt());
        dto.setCustomerId(account.getCustomerId());
        // Note: Customer name will need to be set by service layer if needed

        return dto;
    }

    public Account toEntity(AccountDto dto) {
        if (dto == null) return null;

        Account account = new Account();
        account.setAccountId(dto.getAccountId());
        account.setAccountNumber(dto.getAccountNumber());
        account.setAccountType(dto.getAccountType());
        account.setBalance(dto.getBalance());
        account.setCreatedAt(dto.getCreatedAt());
        account.setUpdatedAt(dto.getUpdatedAt());
        account.setCustomerId(dto.getCustomerId());

        return account;
    }

    public List<AccountDto> toDtoList(List<Account> accounts) {
        return accounts.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }
}
