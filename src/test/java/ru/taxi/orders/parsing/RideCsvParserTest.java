package ru.taxi.orders.parsing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import ru.taxi.orders.domain.Ride;
import ru.taxi.orders.domain.Tariff;

class RideCsvParserTest {

  private final RideCsvParser parser = new RideCsvParser();

  @Test
  void parsesValidLine() throws InvalidRideException {
    Ride r = parser.parseLine("7;Белова Ирина;comfort;12.5;586;2026-11-03T18:40", 2);
    assertEquals(7, r.getId());
    assertEquals("Белова Ирина", r.getDriver());
    assertEquals(Tariff.COMFORT, r.getTariff());
    assertEquals(586.0, r.getPrice(), 1e-9);
    assertEquals(LocalDateTime.of(2026, 11, 3, 18, 40), r.getTimestamp());
  }

  @Test
  void reportsLineNumberAndReason() {
    InvalidRideException e =
        assertThrows(
            InvalidRideException.class,
            () -> parser.parseLine("1;Жуков Павел;ECONOMY;4.2;двести;2026-11-15T13:00", 70));
    assertEquals(70, e.getLineNumber());
    assertTrue(e.getMessage().contains("не число"));
  }

  @Test
  void rejectsBadDateNegativeDistanceAndMissingField() {
    assertThrows(
        InvalidRideException.class,
        () -> parser.parseLine("1;А;ECONOMY;3;100;2026-11-31T09:30", 2));
    assertThrows(
        InvalidRideException.class,
        () -> parser.parseLine("1;А;ECONOMY;-3;100;2026-11-30T09:30", 2));
    assertThrows(InvalidRideException.class, () -> parser.parseLine("1;А;ECONOMY;3;100", 2));
  }

  @Test
  void readSkipsBrokenLinesAndWriteRoundTrips() throws IOException {
    Path in = Files.createTempFile("rides", ".csv");
    Path out = Files.createTempFile("rides-out", ".csv");
    try {
      Files.writeString(
          in,
          RideCsvParser.HEADER
              + "\n1;А;ECONOMY;3.0;174;2026-11-01T08:00\n"
              + "2;Б;LUX;3.0;174;2026-11-01T08:00\n"
              + "\n"
              + "3;В;BUSINESS;10.0;899;2026-11-01T09:00\n",
          StandardCharsets.UTF_8);
      List<Ride> rides = parser.read(in);
      assertEquals(2, rides.size());
      assertEquals(1, parser.getRejected());

      parser.write(out, rides);
      List<Ride> again = new RideCsvParser().read(out);
      assertEquals(rides, again);
      assertEquals(899.0, again.get(1).getPrice(), 1e-9);
    } finally {
      Files.deleteIfExists(in);
      Files.deleteIfExists(out);
    }
  }
}
