package com.financialclearing.account.application.service;

import com.financialclearing.account.domain.model.Account;
import com.financialclearing.account.domain.port.outbound.AccountEventPublisher;
import com.financialclearing.account.domain.port.outbound.AccountRepository;
import com.financialclearing.common.command.ReleaseAccountReservationCommand;
import com.financialclearing.common.command.ReserveAccountFundsCommand;
import com.financialclearing.common.event.AccountFundsReservedEvent;
import com.financialclearing.common.event.AccountReservationFailedEvent;
import com.financialclearing.common.event.AccountReservationReleasedEvent;
import com.financialclearing.common.exception.AccountNotFoundException;
import com.financialclearing.common.util.EventIdGenerator;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class AccountReservationService {

    private final AccountRepository accountRepository;
    private final AccountEventPublisher accountEventPublisher;

    public AccountReservationService(AccountRepository accountRepository,
                                     AccountEventPublisher accountEventPublisher) {
        this.accountRepository = accountRepository;
        this.accountEventPublisher = accountEventPublisher;
    }

    public void reserveFunds(ReserveAccountFundsCommand command) {
        Account account = accountRepository.findById(command.sourceAccountId())
                .orElseThrow(() -> new AccountNotFoundException(
                        "Account not found: " + command.sourceAccountId()));

        try {
            account.reserveFunds(command.amount());
            accountRepository.save(account);

            String reservationId = UUID.randomUUID().toString();
            accountEventPublisher.publishFundsReserved(new AccountFundsReservedEvent(
                    EventIdGenerator.generate(),
                    command.sagaId(),
                    command.transactionId(),
                    command.sourceAccountId(),
                    command.amount(),
                    command.currency(),
                    reservationId,
                    Instant.now()
            ));
        } catch (Exception e) {
            accountEventPublisher.publishReservationFailed(new AccountReservationFailedEvent(
                    EventIdGenerator.generate(),
                    command.sagaId(),
                    command.transactionId(),
                    command.sourceAccountId(),
                    e.getMessage(),
                    Instant.now()
            ));
        }
    }

    public void releaseReservation(ReleaseAccountReservationCommand command) {
        accountRepository.findById(command.sourceAccountId()).ifPresent(account -> {
            // Release the full reserved balance for this transaction
            account.releaseFundsReservation(account.getReservedBalance());
            accountRepository.save(account);

            accountEventPublisher.publishReservationReleased(new AccountReservationReleasedEvent(
                    EventIdGenerator.generate(),
                    command.sagaId(),
                    command.transactionId(),
                    UUID.randomUUID().toString(),
                    Instant.now()
            ));
        });
    }
}
