package br.com.zenon;

import java.math.BigDecimal;
import java.util.List;

public class DBMain {

    void main() {
        ConnectionFactory.getConnection();

        IO.println("Conexão com o banco de dados estabelecida com sucesso!");
        IO.println("");

        var repository = new TransactionSQLRepository();

        IO.println(" ");
        IO.println("***************************************************************************************");
        IO.println(" ");

        var transactionIngestor = new TransactionIngestor();

        long startTimeSQL = System.nanoTime();

        List<Transaction> transactions = transactionIngestor
                .readNew("data/PS_20174392719_1491204439457_log.csv");

        IO.println(transactions.size());

        IO.println(" ");

        IO.println("Iniciando adição das transações no banco de dados...");

        IO.println(" ");

        transactions.forEach(repository::save);

        long endTimeSQL = System.nanoTime();

        IO.println("Tempo de inserção no banco de dados - SQL: " + (endTimeSQL - startTimeSQL) / 1_000_000.0 + " ms.");

        IO.println(" ");

        repository.findByOriginName("C1231006815")
                .ifPresentOrElse(IO::println, () -> IO.println("Transação não encontrada para: C1231006815"));
    }
}