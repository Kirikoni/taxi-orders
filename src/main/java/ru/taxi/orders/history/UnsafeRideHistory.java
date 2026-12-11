package ru.taxi.orders.history;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import ru.taxi.orders.domain.Ride;

/**
 * НЕпотокобезопасная история на обычном ArrayList. Используется только для демонстрации
 * (параметр unsafe=true): при одновременной записи из нескольких потоков часть поездок
 * теряется или возникает исключение.
 */
public final class UnsafeRideHistory implements RideHistory {

  private final List<Ride> rides = new ArrayList<>();

  public UnsafeRideHistory(Collection<Ride> initial) {
    rides.addAll(initial);
  }

  @Override
  public void add(Ride ride) {
    rides.add(ride);
  }

  @Override
  public int size() {
    return rides.size();
  }

  @Override
  public List<Ride> snapshot() {
    List<Ride> copy = new ArrayList<>(rides);
    copy.removeIf(r -> r == null);
    copy.sort(Comparator.comparingLong(Ride::getId));
    return copy;
  }
}
