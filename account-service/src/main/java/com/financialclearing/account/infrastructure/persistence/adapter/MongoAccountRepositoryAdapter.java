package com.financialclearing.account.infrastructure.persistence.adapter;

import com.financialclearing.account.domain.model.Account;
import com.financialclearing.account.domain.model.AccountId;
import com.financialclearing.account.domain.model.AccountStatus;
import com.financialclearing.account.domain.port.outbound.AccountRepository;
import com.financialclearing.account.infrastructure.persistence.entity.AccountDocument;
import com.financialclearing.account.infrastructure.persistence.repository.SpringDataAccountRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class MongoAccountRepositoryAdapter implements AccountRepository {

    private final SpringDataAccountRepository springDataRepository;

    public MongoAccountRepositoryAdapter(SpringDataAccountRepository springDataRepository) {
        this.springDataRepository = springDataRepository;
    }

    @Override
    public Account save(Account account) {
        AccountDocument doc = toDocument(account);
        AccountDocument saved = springDataRepository.save(doc);
        return toDomain(saved);
    }

    @Override
    public Optional<Account> findById(String accountId) {
        return springDataRepository.findById(accountId).map(this::toDomain);
    }

    private AccountDocument toDocument(Account account) {
        AccountDocument doc = new AccountDocument();
        doc.setId(account.getAccountId().value());
        doc.setOwnerId(account.getOwnerId());
        doc.setAvailableBalance(account.getAvailableBalance());
        doc.setReservedBalance(account.getReservedBalance());
        doc.setCurrency(account.getCurrency());
        doc.setStatus(account.getStatus().name());
        doc.setCreatedAt(account.getCreatedAt());
        doc.setLastUpdatedAt(account.getLastUpdatedAt());
        return doc;
    }

    private Account toDomain(AccountDocument doc) {
        Account account = new Account(
                new AccountId(doc.getId()),
                doc.getOwnerId(),
                doc.getAvailableBalance(),
                doc.getCurrency(),
                AccountStatus.valueOf(doc.getStatus())
        );
        // Restore reserved balance via reflection-free approach: if reserved > 0, manually re-reserve
        // We use the raw fields approach by reconstructing through the domain's internal state.
        // Since Account doesn't expose setReservedBalance, we hold reserved amount in the document
        // and reconcile by reserving the difference after construction.
        if (doc.getReservedBalance() != null && doc.getReservedBalance().signum() > 0) {
            // Add reserved back to available temporarily so reserveFunds can subtract it
            // The doc.availableBalance already stored the post-reservation available balance,
            // so the Account constructor set it correctly. We just need to set reservedBalance.
            // We do this via a package-level approach: call reserveFunds with the reserved amount
            // but availableBalance was stored as the already-reduced value, so we need to restore first.
            // Simplest: reconstruct with total = available + reserved, then reserve.
            java.math.BigDecimal totalBalance = doc.getAvailableBalance().add(doc.getReservedBalance());
            Account reconstructed = new Account(
                    new AccountId(doc.getId()),
                    doc.getOwnerId(),
                    totalBalance,
                    doc.getCurrency(),
                    AccountStatus.valueOf(doc.getStatus())
            );
            reconstructed.reserveFunds(doc.getReservedBalance());
            return reconstructed;
        }
        return account;
    }
}
