package ru.taxi.orders.simulation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import ru.taxi.orders.domain.Ride;
import ru.taxi.orders.history.ConcurrentRideHistory;

class ShiftSimulatorTest {

  @Test
  void historyGrowsByDriversTimesRides() throws InterruptedException {
    ConcurrentRideHistory history = new ConcurrentRideHistory();
    List<String> drivers = List.of("А", "Б", "В", "Г", "Д");
    ShiftSimulator.Result r =
        new ShiftSimulator(history, 100)
            .run(drivers, 200, LocalDateTime.of(2026, 12, 1, 8, 0), 1L);

    assertTrue(r.consistent());
    assertEquals(1000, r.planned());
    assertEquals(1000, history.size());
    List<Ride> rides = history.snapshot();
    assertEquals(101L, rides.get(0).getId());
    assertEquals(1100L, rides.get(rides.size() - 1).getId());
  }
}
