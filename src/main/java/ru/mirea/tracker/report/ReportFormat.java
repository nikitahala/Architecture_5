package ru.mirea.tracker.report;

import java.io.IOException;
import java.util.Map;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;

@FunctionalInterface
public interface ReportFormat {
    String render(ReportQuery query, Map<String, Long> seconds) throws IOException;

    ReportFormat TEXT = (query, rows) -> {
        StringBuilder text = new StringBuilder();
        rows.forEach((task, value) -> text.append(task).append(" — ").append(value).append(" с\n"));
        return text.append("Итого: ").append(rows.values().stream().mapToLong(Long::longValue).sum())
                .append(" с\n").toString();
    };

    ReportFormat CSV = (query, rows) -> {
        StringBuilder text = new StringBuilder();
        try (CSVPrinter csv = new CSVPrinter(text, CSVFormat.DEFAULT)) {
            csv.printRecord("task", "from_utc", "until_utc", "seconds");
            for (var row : rows.entrySet()) {
                csv.printRecord(row.getKey(), query.from(), query.until(), row.getValue());
            }
        }
        return text.toString();
    };
}
