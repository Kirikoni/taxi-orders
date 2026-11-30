package ru.taxi.orders.domain;

import java.time.LocalDateTime;
import java.util.Objects;

/** Завершённая поездка. Неизменяемый объект. */
public final class Ride {

  private final long id;
  private final String driver;
  private final Tariff tariff;
  private final double distance;
  private final double price;
  private final LocalDateTime timestamp;

  public Ride(
      long id,
      String driver,
      Tariff tariff,
      double distance,
      double price,
      LocalDateTime timestamp) {
    if (driver == null || driver.isBlank()) {
      throw new IllegalArgumentException("не указан водитель");
    }
    if (distance <= 0) {
      throw new IllegalArgumentException("расстояние должно быть > 0: " + distance);
    }
    if (price <= 0) {
      throw new IllegalArgumentException("цена должна быть > 0: " + price);
    }
    this.id = id;
    this.driver = driver.trim();
    this.tariff = Objects.requireNonNull(tariff, "tariff");
    this.distance = distance;
    this.price = price;
    this.timestamp = Objects.requireNonNull(timestamp, "timestamp");
  }

  public long getId() {
    return id;
  }

  public String getDriver() {
    return driver;
  }

  public Tariff getTariff() {
    return tariff;
  }

  public double getDistance() {
    return distance;
  }

  public double getPrice() {
    return price;
  }

  public LocalDateTime getTimestamp() {
    return timestamp;
  }

  @Override
  public boolean equals(Object o) {
    return o instanceof Ride other && id == other.id;
  }

  @Override
  public int hashCode() {
    return Long.hashCode(id);
  }

  @Override
  public String toString() {
    return "Ride#" + id + "[" + driver + ", " + tariff + ", " + price + "]";
  }
}
