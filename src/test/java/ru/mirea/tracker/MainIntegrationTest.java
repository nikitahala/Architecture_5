package ru.mirea.tracker;

import java.io.*;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

class MainIntegrationTest {
    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "start Код;stop|task=Код", "stop|Нет активного таймера",
        "start A;start B|Уже запущено: A", "report|Итого: 0 с",
        "csv|task,from_utc,until_utc,seconds", "report 2026-01-01|Нужны две даты",
        "unknown|Неизвестная команда"})
    void console(String commands, String expected) throws Exception {
        var in = System.in;
        var out = System.out;
        var buffer = new ByteArrayOutputStream();
        try {
            var script = commands.replace(';', '\n') + "\nexit\nstart AFTER_EXIT\nstop\n";
            System.setIn(new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
            Main.main(new String[0]);
        } finally {
            System.setIn(in);
            System.setOut(out);
        }
        var result = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(result.contains(expected), result);
        assertFalse(result.contains("AFTER_EXIT"));
    }
}
