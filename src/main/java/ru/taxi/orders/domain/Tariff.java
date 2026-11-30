package ru.taxi.orders.domain;

/** Тариф такси: стоимость подачи и цена за километр. */
public enum Tariff {
  ECONOMY(99, 25),
  COMFORT(149, 35),
  BUSINESS(299, 60);

  private final int baseFare;
  private final int perKm;

  Tariff(int baseFare, int perKm) {
    this.baseFare = baseFare;
    this.perKm = perKm;
  }

  /** Расчётная стоимость поездки на заданное расстояние, округлённая до рубля. */
  public double priceFor(double distanceKm) {
    if (distanceKm < 0) {
      throw new IllegalArgumentException("отрицательное расстояние");
    }
    return Math.round(baseFare + perKm * distanceKm);
  }

  /** Разбор названия без учёта регистра. */
  public static Tariff of(String name) {
    for (Tariff t : values()) {
      if (t.name().equalsIgnoreCase(name.trim())) {
        return t;
      }
    }
    throw new IllegalArgumentException("неизвестный тариф: " + name);
  }
}
