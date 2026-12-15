package ru.mirea.tracker;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.Scanner;
import ru.mirea.tracker.report.*;
import ru.mirea.tracker.service.Tracker;

public final class Main {
    public static void main(String[] args) throws IOException {
        Tracker tracker = new Tracker(Clock.systemUTC());
        System.out.println("start <задача> | stop | report [с по] | csv [с по] | exit");
        System.out.println("Даты: ГГГГ-ММ-ДД. Данные хранятся до выхода из программы.");
        Scanner input = new Scanner(System.in, StandardCharsets.UTF_8);
        while (input.hasNextLine()) {
            String[] parts = input.nextLine().strip().split("\\s+", 2);
            try {
                switch (parts[0]) {
                    case "start" -> {
                        tracker.start(parts.length == 2 ? parts[1] : "");
                        System.out.println("Таймер запущен");
                    }
                    case "stop" -> System.out.println(tracker.stop());
                    case "report", "csv" -> {
                        LocalDate first = LocalDate.now(), last = first;
                        if (parts.length == 2) {
                            String[] dates = parts[1].split("\\s+");
                            if (dates.length != 2) throw new IllegalArgumentException("Нужны две даты");
                            first = LocalDate.parse(dates[0]);
                            last = LocalDate.parse(dates[1]);
                        }
                        var period = ReportQuery.builder().dates(first, last).build();
                        var format = parts[0].equals("csv") ? ReportFormat.CSV : ReportFormat.TEXT;
                        System.out.print(tracker.report(period, format));
                    }
                    case "exit" -> { return; }
                    default -> System.out.println("Неизвестная команда");
                }
            } catch (IllegalArgumentException | IllegalStateException | DateTimeException ex) {
                System.out.println(ex.getMessage());
            }
        }
    }
}
