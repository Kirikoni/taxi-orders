package ru.taxi.orders.simulation;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.logging.Level;
import java.util.logging.Logger;
import ru.taxi.orders.history.RideHistory;

/**
 * Запускает T потоков-водителей, которые одновременно пишут поездки в общую историю, и
 * проверяет, что в истории ровно столько новых записей, сколько поездок выполнено.
 */
public class ShiftSimulator {

  private static final Logger LOG = Logger.getLogger("simulation");

  /** Итог смены. */
  public record Result(int planned, int completed, int added, int failedThreads, long millis) {
    /** Все потоки отработали без сбоев, и в истории ровно T x R новых записей. */
    public boolean consistent() {
      return planned == added && completed == planned && failedThreads == 0;
    }
  }

  private final RideHistory history;
  private final long firstFreeId;

  public ShiftSimulator(RideHistory history, long lastUsedId) {
    this.history = history;
    this.firstFreeId = lastUsedId;
  }

  public Result run(List<String> drivers, int ridesPerDriver, LocalDateTime start, long seed)
      throws InterruptedException {
    int before = history.size();
    AtomicLong ids = new AtomicLong(firstFreeId);
    AtomicInteger failed = new AtomicInteger();
    List<DriverShift> shifts = new ArrayList<>();
    List<Thread> threads = new ArrayList<>();

    for (int i = 0; i < drivers.size(); i++) {
      DriverShift shift =
          new DriverShift(drivers.get(i), ridesPerDriver, history, ids, start, seed + i);
      Thread t = new Thread(shift, "driver-" + (i + 1));
      t.setUncaughtExceptionHandler(
          (th, ex) -> {
            failed.incrementAndGet();
            LOG.log(Level.SEVERE, "сбой в потоке " + th.getName() + ": " + ex, ex);
          });
      shifts.add(shift);
      threads.add(t);
    }

    long t0 = System.currentTimeMillis();
    LOG.info("старт смены: водителей " + drivers.size() + ", поездок на каждого " + ridesPerDriver);
    for (Thread t : threads) {
      t.start();
    }
    for (Thread t : threads) {
      t.join();
    }
    long millis = System.currentTimeMillis() - t0;

    int planned = drivers.size() * ridesPerDriver;
    int completed = shifts.stream().mapToInt(DriverShift::getCompleted).sum();
    int added = history.size() - before;
    Result result = new Result(planned, completed, added, failed.get(), millis);
    if (result.consistent()) {
      LOG.info("смена завершена: добавлено " + added + " из " + planned);
    } else {
      LOG.severe("НЕСОВПАДЕНИЕ: ожидалось " + planned + ", в истории " + added);
    }
    return result;
  }
}
