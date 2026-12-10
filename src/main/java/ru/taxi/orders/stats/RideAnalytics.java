package ru.taxi.orders.stats;

import java.util.Collection;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import ru.taxi.orders.domain.Ride;
import ru.taxi.orders.domain.Tariff;

/** Аналитика по истории поездок. */
public class RideAnalytics {

  private final List<Ride> rides;

  public RideAnalytics(Collection<Ride> rides) {
    this.rides = List.copyOf(rides);
  }

  /** Выручка по водителям, по убыванию. */
  public Map<String, Double> revenueByDriver() {
    Map<String, Double> sums =
        rides.stream()
            .collect(
                Collectors.groupingBy(
                    Ride::getDriver, Collectors.summingDouble(Ride::getPrice)));
    return sortDesc(sums);
  }

  /** Средняя цена поездки по каждому тарифу. */
  public Map<Tariff, Double> averagePriceByTariff() {
    return rides.stream()
        .collect(
            Collectors.groupingBy(
                Ride::getTariff,
                () -> new EnumMap<>(Tariff.class),
                Collectors.averagingDouble(Ride::getPrice)));
  }

  /** Топ-N водителей по числу поездок (при равенстве — по имени). */
  public List<Map.Entry<String, Long>> topDriversByRides(int n) {
    Map<String, Long> counts =
        rides.stream().collect(Collectors.groupingBy(Ride::getDriver, Collectors.counting()));
    return counts.entrySet().stream()
        .sorted(
            Map.Entry.<String, Long>comparingByValue()
                .reversed()
                .thenComparing(Map.Entry.comparingByKey()))
        .limit(n)
        .toList();
  }

  public double totalRevenue() {
    return rides.stream().mapToDouble(Ride::getPrice).sum();
  }

  public int count() {
    return rides.size();
  }

  private static Map<String, Double> sortDesc(Map<String, Double> map) {
    return map.entrySet().stream()
        .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
        .collect(
            Collectors.toMap(
                Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
  }
}
