package com.financialclearing.reconciliation.infrastructure.messaging.consumer;

import com.financialclearing.common.command.RecordReconciliationCommand;
import com.financialclearing.reconciliation.application.service.ReconciliationService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Consumer;

@Configuration
public class ReconciliationCommandConsumer {

    private final ReconciliationService reconciliationService;

    public ReconciliationCommandConsumer(ReconciliationService reconciliationService) {
        this.reconciliationService = reconciliationService;
    }

    @Bean
    public Consumer<RecordReconciliationCommand> recordReconciliation() {
        return reconciliationService::recordReconciliation;
    }
}
