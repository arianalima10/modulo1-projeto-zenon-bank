package br.com.zenon;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * @param step           Maps a unit of time in the real world. In this case 1 step is 1 hour of time.
 * @param type           Transaction Type;
 * @param amount         Amount of the transaction in local currency.
 * @param origin         Transaction Customer;
 * @param recipient      Transaction Customer;
 * @param isFraud        Identifies a fraudulent transaction (1) and non fraudulent (0).
 * @param isFlaggedFraud Identifies a Flagged Fraud transaction (1) and non fraudulent (0).
 */
public record Transaction(int step, TransactionType type, BigDecimal amount, TransactionCustomer origin,
                          TransactionCustomer recipient, boolean isFraud, boolean isFlaggedFraud) {

    public Transaction{
        Objects.requireNonNull(type);
        Objects.requireNonNull(amount);
        Objects.requireNonNull(origin);
        Objects.requireNonNull(recipient);

        if (step <= 0)
            throw new IllegalArgumentException("O valor de step deve ser positivo: " + step);

        if(amount.signum() < 0)
            throw new IllegalArgumentException("O valor de amount deve ser positivo: " + amount);
    }
}