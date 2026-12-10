package ru.taxi.orders.stats;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import ru.taxi.orders.domain.Tariff;

/** Текстовый отчёт по аналитике: печать в консоль и сохранение в файл. */
public final class ReportPrinter {

  private static final Locale RU = Locale.forLanguageTag("ru");

  private ReportPrinter() {}

  public static String render(RideAnalytics a, int top) {
    StringWriter buf = new StringWriter();
    PrintWriter out = new PrintWriter(buf);
    out.printf(
        RU, "Поездок в истории: %d, общая выручка: %,.0f руб.%n", a.count(), a.totalRevenue());

    out.println();
    out.println("Выручка по водителям:");
    int rank = 1;
    for (Map.Entry<String, Double> e : a.revenueByDriver().entrySet()) {
      out.printf(RU, "%3d. %-22s %,12.0f руб.%n", rank++, e.getKey(), e.getValue());
    }

    out.println();
    out.println("Средняя цена по тарифам:");
    for (Map.Entry<Tariff, Double> e : a.averagePriceByTariff().entrySet()) {
      out.printf(RU, "     %-10s %,10.2f руб.%n", e.getKey(), e.getValue());
    }

    out.println();
    out.println("Топ-" + top + " водителей по числу поездок:");
    List<Map.Entry<String, Long>> best = a.topDriversByRides(top);
    for (int i = 0; i < best.size(); i++) {
      out.printf("%3d. %-22s %d поездок%n", i + 1, best.get(i).getKey(), best.get(i).getValue());
    }
    out.flush();
    return buf.toString();
  }

  public static void save(Path file, String text) throws IOException {
    Path parent = file.toAbsolutePath().getParent();
    if (parent != null) {
      Files.createDirectories(parent);
    }
    Files.writeString(file, text, StandardCharsets.UTF_8);
  }
}
