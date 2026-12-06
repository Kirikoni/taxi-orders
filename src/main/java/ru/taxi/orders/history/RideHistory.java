package ru.taxi.orders.history;

import java.util.List;
import ru.taxi.orders.domain.Ride;

/** Общая история завершённых поездок. */
public interface RideHistory {

  void add(Ride ride);

  int size();

  /** Снимок истории, отсортированный по id. */
  List<Ride> snapshot();
}
