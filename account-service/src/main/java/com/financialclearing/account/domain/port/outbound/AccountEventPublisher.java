package com.financialclearing.account.domain.port.outbound;

import com.financialclearing.common.event.AccountFundsReservedEvent;
import com.financialclearing.common.event.AccountReservationFailedEvent;
import com.financialclearing.common.event.AccountReservationReleasedEvent;

public interface AccountEventPublisher {
    void publishFundsReserved(AccountFundsReservedEvent event);
    void publishReservationFailed(AccountReservationFailedEvent event);
    void publishReservationReleased(AccountReservationReleasedEvent event);
}
