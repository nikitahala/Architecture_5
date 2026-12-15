package ru.mirea.tracker;

import java.time.Instant;
import java.util.Map;
import org.apache.commons.csv.CSVFormat;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import ru.mirea.tracker.report.*;
import static org.junit.jupiter.api.Assertions.*;

class ReportFormatTest {
    private final ReportQuery query = new ReportQuery(Instant.EPOCH, Instant.EPOCH.plusSeconds(90000), null);

    @ParameterizedTest
    @ValueSource(strings = {"Код","A,B","A\"B","A\nB"," A ","🕒"})
    void csvRoundTrip(String name) throws Exception {
        String data = ReportFormat.CSV.render(query, Map.of(name, 37L));
        try (var parser = org.apache.commons.csv.CSVParser.parse(data, CSVFormat.DEFAULT)) {
            var rows = parser.getRecords();
            assertEquals(2, rows.size());
            assertEquals(4, rows.get(1).size());
            assertEquals(name, rows.get(1).get(0));
            assertEquals("37", rows.get(1).get(3));
        }
    }

    @ParameterizedTest
    @ValueSource(longs = {0,1,59,60,3600,86400})
    void textTotal(long seconds) throws Exception {
        var result = ReportFormat.TEXT.render(query, Map.of("A", seconds, "B", 2L));
        assertTrue(result.endsWith("Итого: " + (seconds + 2) + " с\n"));
    }
}
