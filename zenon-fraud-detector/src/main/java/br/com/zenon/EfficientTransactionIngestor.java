package br.com.zenon;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class EfficientTransactionIngestor {

    public static final int LINE_BATCH_SIZE = 2_500;

    private final Semaphore dbPermits = new Semaphore(10);

    public void readAsBatch(String fileName, Consumer<List<Transaction>> batchConsumer) {
        Path p = Path.of(fileName);

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
             Stream<String> lines = Files.lines(p).skip(1)) {

            var iterator = lines.iterator();
            if (iterator.hasNext()) iterator.next();

            List<String> lineBatch = new ArrayList<>(LINE_BATCH_SIZE);
            while (iterator.hasNext()) {
                String line = iterator.next();
                lineBatch.add(line);

                if (lineBatch.size() >= LINE_BATCH_SIZE) {
                    IO.println("Executando batch ingestor...");
                    final List<String> currentLineBatch = List.copyOf(lineBatch);
                    executor.submit(() -> {
                        try {
                            executeBatch(currentLineBatch, batchConsumer);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    });
                    lineBatch.clear();
                }
            }

            IO.println(" ");

            if (!lineBatch.isEmpty()) {
                IO.println("Executando batch final ingestor...");
                final List<String> currentLineBatch = List.copyOf(lineBatch);
                executor.submit(() -> {
                    try {
                        executeBatch(currentLineBatch, batchConsumer);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }

        } catch (Exception e) {
            throw new RuntimeException("Error reading file: " + fileName, e);
        }

    }

    private void executeBatch(List<String> lineBatch, Consumer<List<Transaction>> batchConsumer) {
        List<Transaction> transactionBatch = lineBatch
                .stream()
                .map(this::parseTransaction) // Faz o map e o parse da Transação, para verificar se tem valores inválidos.
                .filter(Optional::isPresent)  // Pega apenas as linhas que tem informações/está presente.
                .map(Optional::get) // Pega os valores presentes no "Optional" da linha da transação.
                .toList();

        try {
            // ("Fica preso"), Limitando a concorrência das virtual Threads, p/ não estourar o banco de dados.
            dbPermits.acquire();
            try {
                // Consumindo as transações do batch.
                batchConsumer.accept(transactionBatch);
            } finally { // Dando certo ou errado!
                // liberando o "Consumer" do saveAll do banco de dados.
                dbPermits.release();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private Optional<Transaction> parseTransaction(String line) {
        try {
            // chunks = pedaços
            String[] chunks = line.split(",");

            int step = Integer.parseInt(chunks[0]);

            TransactionType type = TransactionType.valueOf(chunks[1]);

            if ((chunks[2]) == null || (chunks[2]).trim().isEmpty())
                throw new IllegalArgumentException("O valor de Amount não pode ser nulo ou vazio.");
            BigDecimal amount = new BigDecimal(chunks[2]);

            // A tratativa realizada para o campo Amout, pode ser aplicada para todos os outros campos BigDecimal.
            var origin = new TransactionCustomer(chunks[3], new BigDecimal(chunks[4]), new BigDecimal(chunks[5]));
            var recipient = new TransactionCustomer(chunks[6], new BigDecimal(chunks[7]), new BigDecimal(chunks[8]));

            boolean isFraud = "1".equals(chunks[9]);
            boolean isFlaggedFraud = "1".equals(chunks[10]);

            return Optional.of(new Transaction(step, type, amount, origin, recipient, isFraud, isFlaggedFraud));

        } catch (Exception e) {
            System.err.println("Error parsing line: " + line + " | " + e.getMessage());
        }
        return Optional.empty();
    }
}