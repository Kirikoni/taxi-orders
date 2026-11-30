package ru.taxi.orders.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class TariffTest {

  @Test
  void priceIsBaseFarePlusDistance() {
    assertEquals(99 + 25 * 10.0, Tariff.ECONOMY.priceFor(10), 1e-9);
    assertEquals(299 + 60 * 2.5, Tariff.BUSINESS.priceFor(2.5), 1e-9);
  }

  @Test
  void parsesNameIgnoringCase() {
    assertEquals(Tariff.COMFORT, Tariff.of(" comfort "));
  }

  @Test
  void rejectsUnknownTariff() {
    assertThrows(IllegalArgumentException.class, () -> Tariff.of("LUX"));
  }
}
