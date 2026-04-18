package br.com.zenon;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class TransactionIngestor {

    public static final int FRAUD_LIMIT = 100_000;

    public List<Transaction> readNew(String fileName) {
        Path path = Path.of(fileName);
        try {
            List<String> lines = Files.readAllLines(path);

            return lines.stream()
                    .skip(1) // skip header = pular a primeira linha do arquivo, que é o header
                    .limit(FRAUD_LIMIT)
                    .map(this::parseTransaction) // Faz o map e o parse da Transação, para verificar se tem valores inválidos.
                    .filter(Optional::isPresent)  // Pega apenas as linhas que tem informações/está presente.
                    .map(Optional::get) // Pega os valores presentes no "Optional" da linha da transação.
                    .toList();

        } catch (Exception e) {
            throw new RuntimeException("Error reading file: " + fileName, e);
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