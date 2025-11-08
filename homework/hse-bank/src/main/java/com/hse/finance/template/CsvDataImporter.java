package com.hse.finance.template;

import com.hse.finance.domain.Operation;
import com.hse.finance.domain.OperationType;
import com.hse.finance.domain.Ids;
import com.hse.finance.storage.FinanceData;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.context.annotation.Component;

@Component
public class CsvDataImporter extends DataImporter {
    @Override
    protected FinanceData parse(String content) {
        if (content.isBlank()) {
            return new FinanceData();
        }
        String[] lines = content.split("\r?\n");
        if (lines.length == 0) {
            return new FinanceData();
        }
        Map<String, Integer> headerIndex = headerIndex(parseLine(lines[0]));
        List<Operation> operations = new ArrayList<>();
        for (int i = 1; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) {
                continue;
            }
            List<String> values = parseLine(line);
            String id = Ids.requireId(value(values, headerIndex, "id"));
            OperationType type = OperationType.valueOf(value(values, headerIndex, "type").toUpperCase());
            String accountId = Ids.requireId(value(values, headerIndex, "bankAccountId"));
            String categoryId = Ids.requireId(value(values, headerIndex, "categoryId"));
            BigDecimal amount = new BigDecimal(value(values, headerIndex, "amount"));
            LocalDate date = LocalDate.parse(value(values, headerIndex, "date"));
            String description = headerIndex.containsKey("description")
                    ? values.get(headerIndex.get("description"))
                    : "";
            operations.add(new Operation(id, type, accountId, categoryId, amount, date, description));
        }
        return new FinanceData(List.of(), List.of(), operations);
    }

    private Map<String, Integer> headerIndex(List<String> header) {
        Map<String, Integer> index = new HashMap<>();
        for (int i = 0; i < header.size(); i++) {
            index.put(header.get(i), i);
        }
        return index;
    }

    private String value(List<String> values, Map<String, Integer> header, String column) {
        Integer idx = header.get(column);
        if (idx == null || idx >= values.size()) {
            throw new IllegalStateException("Отсутствует столбец " + column + " в CSV");
        }
        return values.get(idx);
    }

    private List<String> parseLine(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (ch == ',' && !inQuotes) {
                values.add(current.toString());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        values.add(current.toString());
        return values;
    }
}
