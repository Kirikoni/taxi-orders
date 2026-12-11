package ru.taxi.orders.app;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.logging.Level;
import java.util.logging.Logger;
import ru.taxi.orders.domain.Ride;
import ru.taxi.orders.history.ConcurrentRideHistory;
import ru.taxi.orders.history.RideHistory;
import ru.taxi.orders.history.UnsafeRideHistory;
import ru.taxi.orders.parsing.RideCsvParser;
import ru.taxi.orders.simulation.ShiftSimulator;
import ru.taxi.orders.stats.ReportPrinter;
import ru.taxi.orders.stats.RideAnalytics;

/**
 * Учёт заказов такси. Параметры в виде ключ=значение:
 *
 * <pre>
 * input=data/rides.csv   файл истории поездок
 * drivers=6              число потоков-водителей в смене (T)
 * rides=40               поездок на одного водителя
 * out=out                каталог для отчёта и итоговой истории
 * top=3                  размер топа водителей
 * unsafe=false           true - демонстрация небезопасной истории на ArrayList
 * </pre>
 */
public final class TaxiApp {

  private static final Logger LOG = Logger.getLogger("app");

  private TaxiApp() {}

  public static void main(String[] args) {
    LogSetup.init("taxi.log");
    Map<String, String> opts;
    try {
      opts = parseArgs(args);
    } catch (IllegalArgumentException e) {
      LOG.severe("неверные параметры: " + e.getMessage());
      return;
    }
    try {
      new TaxiApp.Session(opts).run();
    } catch (NoSuchFileException e) {
      LOG.severe("файл не найден: " + e.getFile());
    } catch (IOException e) {
      LOG.log(Level.SEVERE, "ошибка ввода-вывода: " + e.getMessage(), e);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      LOG.severe("работа прервана");
    } catch (IllegalArgumentException e) {
      LOG.severe("неверные параметры: " + e.getMessage());
    }
  }

  static Map<String, String> parseArgs(String[] args) {
    Map<String, String> m = new HashMap<>();
    m.put("input", "data/rides.csv");
    m.put("drivers", "6");
    m.put("rides", "40");
    m.put("out", "out");
    m.put("top", "3");
    m.put("unsafe", "false");
    for (String a : args) {
      int eq = a.indexOf('=');
      if (eq <= 0 || !m.containsKey(a.substring(0, eq))) {
        throw new IllegalArgumentException(
            "'" + a + "', допустимые ключи: " + String.join(", ", new TreeSet<>(m.keySet())));
      }
      m.put(a.substring(0, eq), a.substring(eq + 1));
    }
    return m;
  }

  /** Один запуск приложения с заданными параметрами. */
  static final class Session {
    private final Map<String, String> opts;

    Session(Map<String, String> opts) {
      this.opts = opts;
    }

    private int intOpt(String key) {
      try {
        int v = Integer.parseInt(opts.get(key));
        if (v > 0) {
          return v;
        }
      } catch (NumberFormatException e) {
        // сообщение ниже
      }
      throw new IllegalArgumentException(key + " должно быть целым числом > 0");
    }

    void run() throws IOException, InterruptedException {
      int driversCount = intOpt("drivers");
      int ridesEach = intOpt("rides");
      int top = intOpt("top");
      boolean unsafe = Boolean.parseBoolean(opts.get("unsafe"));
      Path out = Path.of(opts.get("out"));

      LOG.info("старт: файл " + opts.get("input"));
      RideCsvParser parser = new RideCsvParser();
      List<Ride> loaded = parser.read(Path.of(opts.get("input")));
      long lastId = loaded.stream().mapToLong(Ride::getId).max().orElse(0);

      RideHistory history =
          unsafe ? new UnsafeRideHistory(loaded) : new ConcurrentRideHistory(loaded);
      System.out.printf("История до смены: %d поездок (%s)%n",
          history.size(), history.getClass().getSimpleName());

      List<String> drivers = pickDrivers(loaded, driversCount);
      LocalDateTime shiftStart =
          loaded.stream().map(Ride::getTimestamp).max(LocalDateTime::compareTo)
              .orElse(LocalDateTime.of(2026, 12, 1, 8, 0)).plusHours(1);
      ShiftSimulator.Result r =
          new ShiftSimulator(history, lastId).run(drivers, ridesEach, shiftStart, 20L);
      System.out.printf("Смена: %d водителей x %d поездок = %d, добавлено в историю %d%n",
          driversCount, ridesEach, r.planned(), r.added());
      System.out.printf("Сбоев потоков: %d, время %d мс -> %s%n", r.failedThreads(), r.millis(),
          r.consistent() ? "OK, записи не потеряны" : "ОШИБКА: записи потеряны");
      System.out.println("История после смены: " + history.size() + " поездок");

      RideAnalytics analytics = new RideAnalytics(history.snapshot());
      String report = ReportPrinter.render(analytics, top);
      System.out.println();
      System.out.print(report);

      ReportPrinter.save(out.resolve("report.txt"), report);
      parser.write(out.resolve("rides_after_shift.csv"), history.snapshot());
      System.out.println("\nСохранено: " + out.resolve("report.txt") + ", "
          + out.resolve("rides_after_shift.csv"));
      LOG.info("готово");
    }

    /** Водители смены: первые по алфавиту из истории, при нехватке - новые. */
    private static List<String> pickDrivers(List<Ride> rides, int n) {
      List<String> known =
          new ArrayList<>(new TreeSet<>(rides.stream().map(Ride::getDriver).toList()));
      List<String> result = new ArrayList<>();
      for (int i = 0; i < n; i++) {
        result.add(i < known.size() ? known.get(i) : "Новый водитель " + (i + 1));
      }
      return result;
    }
  }
}
