package br.com.zenon;

import java.math.BigDecimal;

/**
 * @param name       Customer or Recipient who initiated the transaction.
 * @param oldBalance Initial balance of the customer or recipient before the transaction.
 * @param newBalance Balance of the customer or recipient after the transaction.
 */
public record TransactionCustomer(String name, BigDecimal oldBalance, BigDecimal newBalance) {

}