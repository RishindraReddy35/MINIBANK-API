package minibankapi.demo.ai;


import minibankapi.demo.account.AccountTransaction;
import minibankapi.demo.account.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(Long id, TransactionType type, BigDecimal amount,
                                  BigDecimal balanceAfter, LocalDateTime createdAt) {
    public static TransactionResponse from(AccountTransaction t) {
        return new TransactionResponse(t.getId(), t.getType(), t.getAmount(),
                t.getBalanceAfter(), t.getCreatedAt());
    }
}
