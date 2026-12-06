package ru.taxi.orders.history;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import ru.taxi.orders.domain.Ride;

/**
 * Потокобезопасная история: неблокирующая очередь {@link ConcurrentLinkedQueue}. Отдельный
 * атомарный счётчик даёт размер за O(1) (size() у очереди обходит все элементы).
 */
public final class ConcurrentRideHistory implements RideHistory {

  private final ConcurrentLinkedQueue<Ride> rides = new ConcurrentLinkedQueue<>();
  private final AtomicInteger count = new AtomicInteger();

  public ConcurrentRideHistory() {}

  public ConcurrentRideHistory(Collection<Ride> initial) {
    rides.addAll(initial);
    count.set(rides.size());
  }

  @Override
  public void add(Ride ride) {
    rides.add(ride);
    count.incrementAndGet();
  }

  @Override
  public int size() {
    return count.get();
  }

  @Override
  public List<Ride> snapshot() {
    List<Ride> copy = new ArrayList<>(rides);
    copy.sort(Comparator.comparingLong(Ride::getId));
    return copy;
  }
}
