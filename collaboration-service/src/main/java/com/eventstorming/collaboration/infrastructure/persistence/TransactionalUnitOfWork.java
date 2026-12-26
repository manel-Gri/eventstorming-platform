package com.eventstorming.collaboration.infrastructure.persistence;

import com.eventstorming.collaboration.application.port.UnitOfWork;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

@Component
public class TransactionalUnitOfWork implements UnitOfWork {

    private final TransactionTemplate transaction;

    public TransactionalUnitOfWork(TransactionTemplate transaction) {
        this.transaction = transaction;
    }

    @Override
    public void execute(Runnable action) {
        transaction.executeWithoutResult(status -> action.run());
    }
}
