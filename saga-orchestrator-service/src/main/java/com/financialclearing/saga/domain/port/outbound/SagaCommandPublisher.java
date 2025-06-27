package com.financialclearing.saga.domain.port.outbound;

import com.financialclearing.common.command.*;

public interface SagaCommandPublisher {

    void publishValidateTransactionCommand(ValidateTransactionCommand command);

    void publishReserveAccountFundsCommand(ReserveAccountFundsCommand command);

    void publishPerformClearingCommand(PerformClearingCommand command);

    void publishRecordReconciliationCommand(RecordReconciliationCommand command);

    void publishReleaseAccountReservationCommand(ReleaseAccountReservationCommand command);

    void publishSendNotificationCommand(SendNotificationCommand command);
}
