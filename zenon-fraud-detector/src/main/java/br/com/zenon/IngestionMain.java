package br.com.zenon;

import java.util.List;

public class IngestionMain {

    void main() {

        var repository = new TransactionSQLRepository();

        var transactionIngestor = new TransactionIngestor();

        long startTimeSQL = System.nanoTime();

        List<Transaction> transactions = transactionIngestor
                .readNew("data/PS_20174392719_1491204439457_log.csv");

        IO.println(transactions.size());

        IO.println(" ");

        IO.println("Iniciando adição das transações no banco de dados...");

        IO.println(" ");

        repository.saveAll(transactions);

        long endTimeSQL = System.nanoTime();

        IO.println("Tempo de ingestão no banco de dados: " + (endTimeSQL - startTimeSQL) / 1_000_000.0 + " ms.");
    }
}