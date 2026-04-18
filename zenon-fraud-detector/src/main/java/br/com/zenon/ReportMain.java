package br.com.zenon;

import br.com.zenon.TransactionReport.Statistics;

public class ReportMain {

    void main() {
        var transactionReport = new TransactionReport();
        Statistics statistics = transactionReport.generateReport("data/PS_20174392719_1491204439457_log.csv");
        IO.println("""
                Total de Linhas: %d
                Total de Fraudes: %d
                Valor Total Transacionado: %.2f
                """.formatted(statistics.totalTransactions(), statistics.totalFrauds(), statistics.totalAmount()));
    }
}
