package ru.taxi.orders.parsing;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import ru.taxi.orders.domain.Ride;
import ru.taxi.orders.domain.Tariff;

/**
 * Чтение и запись файла поездок формата {@code id;driver;tariff;distance;price;timestamp}.
 */
public class RideCsvParser {

  public static final String HEADER = "id;driver;tariff;distance;price;timestamp";
  private static final Logger LOG = Logger.getLogger("parser");
  private static final int FIELDS = 6;

  private int rejected;

  /** Разбор одной строки; lineNumber нужен только для текста ошибки. */
  public Ride parseLine(String line, int lineNumber) throws InvalidRideException {
    String[] p = line.split(";", -1);
    if (p.length != FIELDS) {
      throw new InvalidRideException(
          lineNumber, "ожидалось " + FIELDS + " полей, найдено " + p.length, null);
    }
    try {
      long id = Long.parseLong(p[0].trim());
      Tariff tariff = Tariff.of(p[2]);
      double distance = Double.parseDouble(p[3].trim());
      double price = Double.parseDouble(p[4].trim());
      LocalDateTime time = LocalDateTime.parse(p[5].trim());
      return new Ride(id, p[1], tariff, distance, price, time);
    } catch (NumberFormatException e) {
      throw new InvalidRideException(lineNumber, "не число (" + e.getMessage() + ")", e);
    } catch (DateTimeParseException e) {
      throw new InvalidRideException(lineNumber, "неверная дата '" + p[5].trim() + "'", e);
    } catch (IllegalArgumentException e) {
      throw new InvalidRideException(lineNumber, e.getMessage(), e);
    }
  }

  /** Чтение всего файла: битые строки пропускаются с предупреждением в лог. */
  public List<Ride> read(Path file) throws IOException {
    List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
    List<Ride> rides = new ArrayList<>();
    rejected = 0;
    for (int i = 1; i < lines.size(); i++) { // строка 0 — заголовок
      String line = lines.get(i);
      if (line.isBlank()) {
        continue;
      }
      try {
        rides.add(parseLine(line, i + 1));
      } catch (InvalidRideException e) {
        rejected++;
        LOG.warning(file.getFileName() + ", " + e.getMessage());
      }
    }
    LOG.info(() -> "прочитано поездок: " + rides.size() + ", отклонено строк: " + rejected);
    return rides;
  }

  public int getRejected() {
    return rejected;
  }

  /** Запись поездок в CSV того же формата. */
  public void write(Path file, List<Ride> rides) throws IOException {
    List<String> out = new ArrayList<>(rides.size() + 1);
    out.add(HEADER);
    for (Ride r : rides) {
      out.add(String.join(";",
          String.valueOf(r.getId()),
          r.getDriver(),
          r.getTariff().name(),
          String.valueOf(r.getDistance()),
          String.valueOf(r.getPrice()),
          r.getTimestamp().toString()));
    }
    Path parent = file.toAbsolutePath().getParent();
    if (parent != null) {
      Files.createDirectories(parent);
    }
    Files.write(file, out, StandardCharsets.UTF_8);
  }
}
