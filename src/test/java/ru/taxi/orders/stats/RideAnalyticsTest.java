package ru.taxi.orders.stats;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import ru.taxi.orders.domain.Ride;
import ru.taxi.orders.domain.Tariff;

class RideAnalyticsTest {

  private static final LocalDateTime T = LocalDateTime.of(2026, 11, 20, 12, 0);

  private final RideAnalytics analytics =
      new RideAnalytics(
          List.of(
              new Ride(1, "Анна", Tariff.ECONOMY, 2, 149, T),
              new Ride(2, "Анна", Tariff.ECONOMY, 4, 199, T),
              new Ride(3, "Борис", Tariff.BUSINESS, 10, 899, T),
              new Ride(4, "Вера", Tariff.COMFORT, 3, 254, T),
              new Ride(5, "Вера", Tariff.COMFORT, 5, 324, T),
              new Ride(6, "Вера", Tariff.ECONOMY, 1, 124, T)));

  @Test
  void revenueByDriverSortedDescending() {
    Map<String, Double> revenue = analytics.revenueByDriver();
    assertEquals(List.of("Борис", "Вера", "Анна"), List.copyOf(revenue.keySet()));
    assertEquals(702.0, revenue.get("Вера"), 1e-9);
  }

  @Test
  void averagePriceByTariff() {
    Map<Tariff, Double> avg = analytics.averagePriceByTariff();
    assertEquals((149 + 199 + 124) / 3.0, avg.get(Tariff.ECONOMY), 1e-9);
    assertEquals(289.0, avg.get(Tariff.COMFORT), 1e-9);
    assertEquals(899.0, avg.get(Tariff.BUSINESS), 1e-9);
  }

  @Test
  void topDriversByRideCountWithTieByName() {
    List<Map.Entry<String, Long>> top = analytics.topDriversByRides(3);
    assertEquals("Вера", top.get(0).getKey());
    assertEquals(3L, (long) top.get(0).getValue());
    assertEquals("Анна", top.get(1).getKey());
    assertEquals("Борис", top.get(2).getKey());
  }

  @Test
  void totals() {
    assertEquals(6, analytics.count());
    assertEquals(1949.0, analytics.totalRevenue(), 1e-9);
  }
}
