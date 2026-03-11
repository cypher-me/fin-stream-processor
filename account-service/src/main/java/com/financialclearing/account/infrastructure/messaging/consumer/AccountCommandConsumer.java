package com.financialclearing.account.infrastructure.messaging.consumer;

import com.financialclearing.account.application.service.AccountReservationService;
import com.financialclearing.common.command.ReleaseAccountReservationCommand;
import com.financialclearing.common.command.ReserveAccountFundsCommand;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Consumer;

@Configuration
public class AccountCommandConsumer {

    private final AccountReservationService accountReservationService;

    public AccountCommandConsumer(AccountReservationService accountReservationService) {
        this.accountReservationService = accountReservationService;
    }

    @Bean
    public Consumer<ReserveAccountFundsCommand> reserveAccountFunds() {
        return accountReservationService::reserveFunds;
    }

    @Bean
    public Consumer<ReleaseAccountReservationCommand> releaseAccountReservation() {
        return accountReservationService::releaseReservation;
    }
}
