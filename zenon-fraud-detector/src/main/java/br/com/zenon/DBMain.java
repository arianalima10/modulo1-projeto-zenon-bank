package br.com.zenon;

import java.math.BigDecimal;
import java.util.List;

public class DBMain {

    void main() {
        ConnectionFactory.getConnection();

        IO.println("Conexão com o banco de dados estabelecida com sucesso!");
        IO.println("");

        var repository = new TransactionSQLRepository();

//********************************** TESTE ***************************************************************************
//        repository.findByOriginName("C1000001")
//                .ifPresentOrElse(IO::println, () -> IO.println("Transação não encontrada para: C1000001"));
//
//        IO.println("");
//
//        repository.findByOriginName("C1234567")
//                .ifPresentOrElse(IO::println, () -> IO.println("Transação não encontrada para: C1234567"));
//
//        IO.println(" ");
//        IO.println("***************************************************************************************");
//        IO.println(" ");
//
//        var trans1 = new Transaction(1, TransactionType.PAYMENT, new BigDecimal("9839.64"),
//                new TransactionCustomer("C1231006815",
//                        new BigDecimal("170136.0"),
//                        new BigDecimal("160296.36")),
//                new TransactionCustomer("M1979787155",
//                        new BigDecimal("0.0"),
//                        new BigDecimal("0.0")),
//                false, false);
//
//        repository.save(trans1);
//        IO.println(" ");
//        IO.println("Transação salva com sucesso!");
// ********************************** TESTE ***************************************************************************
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