package br.com.zenon;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FraudAnalyzer {

    private final List<Transaction> transactions;

    public FraudAnalyzer(List<Transaction> transactions){
        Objects.requireNonNull(transactions);
        this.transactions = transactions;
    }

    public long countFrauds(){
        return fraudStream()
                .count();
    }

    public List<BigDecimal> findHighestValueFraudsAmounts(int limit) {
        return highValueFraudStream()
                .map(Transaction::amount)
                .limit(limit)
                .toList();
    }

    public List<String> findTopSuspiciousClients(int limit) {
        return highValueFraudStream()
                .map(transaction -> transaction.origin().name())
                .limit(limit)
                .toList();
    }

    public BigDecimal calculateTotalFraudLoss() {
        return fraudStream()
                // Pega apenas o campo amount/quantidade das transações fraudulentas
                .map(Transaction::amount)
                // Soma todos os valores presentes no "reduce", iniciando do ZERO, e somando os valores presentes no "add".
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Map<TransactionType, Long> countFraudsByType() {
        return fraudStream()
                .collect(Collectors.groupingBy(Transaction::type, Collectors.counting()));
    }

    private Stream<Transaction> fraudStream() {
        return transactions
                .stream()
                .filter(Transaction::isFraud);
    }

    private Stream<Transaction> highValueFraudStream() {
        return fraudStream()
                // Orderna e Compara pelo amount na ordem decrescente.
                .sorted(Comparator.comparing(Transaction::amount).reversed());
    }
}
