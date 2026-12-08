package ru.taxi.orders.simulation;

import java.time.LocalDateTime;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import java.util.logging.Logger;
import ru.taxi.orders.domain.Ride;
import ru.taxi.orders.domain.Tariff;
import ru.taxi.orders.history.RideHistory;

/** Смена одного водителя: выполняет заданное число поездок и пишет их в общую историю. */
public class DriverShift implements Runnable {

  private static final Logger LOG = Logger.getLogger("driver");

  private final String driver;
  private final int rides;
  private final RideHistory history;
  private final AtomicLong idSequence;
  private final LocalDateTime shiftStart;
  private final Random random;
  private int completed;

  public DriverShift(
      String driver,
      int rides,
      RideHistory history,
      AtomicLong idSequence,
      LocalDateTime shiftStart,
      long seed) {
    this.driver = driver;
    this.rides = rides;
    this.history = history;
    this.idSequence = idSequence;
    this.shiftStart = shiftStart;
    this.random = new Random(seed);
  }

  @Override
  public void run() {
    LocalDateTime time = shiftStart;
    Tariff[] tariffs = Tariff.values();
    for (int i = 0; i < rides; i++) {
      Tariff tariff = tariffs[random.nextInt(tariffs.length)];
      double km = Math.round((1 + random.nextDouble() * 24) * 10) / 10.0;
      time = time.plusMinutes(10 + random.nextInt(30));
      Ride ride =
          new Ride(idSequence.incrementAndGet(), driver, tariff, km, tariff.priceFor(km), time);
      history.add(ride);
      completed++;
      Thread.yield(); // даём другим водителям вклиниться
    }
    LOG.info(() -> driver + ": смена окончена, поездок " + completed);
  }

  public String getDriver() {
    return driver;
  }

  /** Число выполненных поездок; читать после join(). */
  public int getCompleted() {
    return completed;
  }
}
