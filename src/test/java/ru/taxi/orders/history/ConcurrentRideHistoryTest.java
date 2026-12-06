package ru.taxi.orders.history;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import ru.taxi.orders.domain.Ride;
import ru.taxi.orders.domain.Tariff;

class ConcurrentRideHistoryTest {

  @Test
  void noRideLostUnderConcurrentWrites() throws InterruptedException {
    ConcurrentRideHistory history = new ConcurrentRideHistory();
    AtomicLong ids = new AtomicLong();
    int threads = 8;
    int perThread = 5_000;
    List<Thread> workers = new ArrayList<>();
    for (int t = 0; t < threads; t++) {
      String driver = "D" + t;
      workers.add(
          new Thread(
              () -> {
                for (int i = 0; i < perThread; i++) {
                  history.add(
                      new Ride(
                          ids.incrementAndGet(),
                          driver,
                          Tariff.ECONOMY,
                          1.0,
                          124,
                          LocalDateTime.of(2026, 12, 1, 8, 0)));
                }
              }));
    }
    workers.forEach(Thread::start);
    for (Thread w : workers) {
      w.join();
    }
    assertEquals(threads * perThread, history.size());
    List<Ride> snapshot = history.snapshot();
    assertEquals(threads * perThread, snapshot.size());
    assertEquals(threads * perThread, new HashSet<>(snapshot).size()); // id без повторов
    assertEquals(1L, snapshot.get(0).getId());
  }
}
