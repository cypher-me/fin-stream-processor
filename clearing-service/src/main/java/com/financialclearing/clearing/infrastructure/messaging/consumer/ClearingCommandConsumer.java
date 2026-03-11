package com.financialclearing.clearing.infrastructure.messaging.consumer;

import com.financialclearing.clearing.application.service.ClearingService;
import com.financialclearing.common.command.PerformClearingCommand;
import com.financialclearing.common.command.RevertClearingCommand;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Consumer;

@Configuration
public class ClearingCommandConsumer {

    private final ClearingService clearingService;

    public ClearingCommandConsumer(ClearingService clearingService) {
        this.clearingService = clearingService;
    }

    @Bean
    public Consumer<PerformClearingCommand> performClearing() {
        return clearingService::performClearing;
    }

    @Bean
    public Consumer<RevertClearingCommand> revertClearing() {
        return clearingService::revertClearing;
    }
}
