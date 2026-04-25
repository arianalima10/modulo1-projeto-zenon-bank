package br.com.zenon;

public class EfficientIngestionMain {

    void main() {

        var repository = new TransactionSQLRepository();

        var transactionIngestor = new EfficientTransactionIngestor();

        long startTimeSQL = System.nanoTime();

        transactionIngestor.readAsBatch("data/PS_20174392719_1491204439457_log.csv", repository::saveAll);

        long endTimeSQL = System.nanoTime();

        IO.println("");
        IO.println("Tempo de ingestão no banco de dados: " + (endTimeSQL - startTimeSQL) / 1_000_000.0 + " ms.");
    }
}