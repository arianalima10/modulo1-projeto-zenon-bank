package br.com.zenon;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class Main {
    void main() {
        var trans1 = new Transaction(1, TransactionType.PAYMENT, new BigDecimal("9839.64"),
                new TransactionCustomer("C1231006815",
                        new BigDecimal("170136.0"),
                        new BigDecimal("160296.36")),
                new TransactionCustomer("M1979787155",
                        new BigDecimal("0.0"),
                        new BigDecimal("0.0")),
                false, false);

        var trans2 = new Transaction(743, TransactionType.CASH_OUT, new BigDecimal("850002.52"),
                new TransactionCustomer("C1280323807",
                        new BigDecimal("850002.52"),
                        new BigDecimal("0")),
                new TransactionCustomer("C873221189",
                        new BigDecimal("6510099.11"),
                        new BigDecimal("7360101.63")),
                true, false);

        IO.println(trans1);
        IO.println(trans2);

        IO.println("*******************************************************************************************");

        var transactionIngestor = new TransactionIngestor();
        List<Transaction> transactions = transactionIngestor
                .readNew("data/PS_20174392719_1491204439457_log.csv");
        //.readOld("data/PS_20174392719_1491204439457_log.csv");
        IO.println(transactions.size());

        transactions.stream().limit(10).forEach(IO::println);

        IO.println("*******************************************************************************************");

        List<Transaction> transactionsBadData = transactionIngestor.readNew("data/paysim_with_bad_data.csv");
        IO.println(transactionsBadData.size());

        transactionsBadData.forEach(IO::println);

        IO.println("*******************************************************************************************");

        var fraudAnalyzer = new FraudAnalyzer(transactions);

        IO.println(" ");
        IO.println("*******************************************************************************************");
        IO.println(" ");

        // Apenas transações onde isFraud == true.
        long fraudCount = fraudAnalyzer.countFrauds();
        IO.println("Total de Fraudes: " + fraudCount);

        IO.println(" ");
        IO.println("*******************************************************************************************");
        IO.println(" ");

        // Imprima as 3 fraudes de maior valor amount.
        List<BigDecimal> highestFraudAmounts = fraudAnalyzer.findHighestValueFraudsAmounts(3);
        IO.println("Top 3 Fraudes de maior valor:");
        highestFraudAmounts.forEach(amount -> IO.println("- %.2f".formatted(amount)));

        IO.println(" ");

        // Top 5 Clientes Suspeitos.
        List<String> suspiciousClients = fraudAnalyzer.findTopSuspiciousClients(5);
        IO.println("Top 5 Clientes Suspeitos:");
        suspiciousClients.forEach(IO::println);

        IO.println(" ");

        // Calcular o Prejuízo Total causado pelas fraudes (soma dos amount).
        BigDecimal totalFraudLoss = fraudAnalyzer.calculateTotalFraudLoss();
        IO.println("Prejuízo Total: " + totalFraudLoss);

        IO.println(" ");

        //Conte quantas fraudes ocorreram por tipo de transação (CASH_OUT, TRANSFER, etc...).
        Map<TransactionType, Long> fraudCountByType  = fraudAnalyzer.countFraudsByType();
        IO.println("Fraudes por tipo:");
        fraudCountByType.forEach((type, count) -> IO.println("- %s: %d".formatted(type, count)));

        IO.println(" ");
        IO.println("*******************************************************************************************");
        IO.println(" ");

        TransactionRepository transactionRepository;
        transactionRepository = new TransactionListRepository(transactions);

        String notFoundOriginName = "C12345";

        transactionRepository
                .findByOriginName(notFoundOriginName)
                .ifPresentOrElse(IO::println,
                        () -> IO.println("Transação não encontrada para o nome: " + notFoundOriginName));

        IO.println(" ");
        IO.println("*******************************************************************************************");
        IO.println(" ");

        String existingOriginName = "C1868032458";

        long startTimeList = System.nanoTime();
        transactionRepository
                .findByOriginName(existingOriginName)
                .ifPresentOrElse(IO::println,
                        () -> IO.println("Transação não encontrada para o nome: " + existingOriginName));

        long endTimeList = System.nanoTime();
        IO.println("Tempo de consulta - List: " + (endTimeList - startTimeList) / 1_000_000.0 + " ms.");

        IO.println(" ");
        IO.println("*******************************************************************************************");
        IO.println(" ");

        transactionRepository = new TransactionMapRepository(transactions);

        startTimeList = System.nanoTime();
        transactionRepository
                .findByOriginName(existingOriginName)
                .ifPresentOrElse(IO::println,
                        () -> IO.println("Transação não encontrada para o nome: " + existingOriginName));

        endTimeList = System.nanoTime();
        IO.println("Tempo de consulta - Map: " + (endTimeList - startTimeList) / 1_000_000.0 + " ms.");
    }
}