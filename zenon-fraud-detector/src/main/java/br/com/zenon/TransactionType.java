package br.com.zenon;

public enum TransactionType {
    /**
     * Depósito.
     */
    CASH_IN,

    /**
     * Saque.
     */
    CASH_OUT,

    /**
     * Débito.
     */
    DEBIT,

    /**
     * Pagamento.
     */
    PAYMENT,

    /**
     * Transferência.
     */
    TRANSFER
}