# Учёт заказов такси (РГР, вариант 20)

Java Core-приложение: читает историю поездок из CSV, моделирует смену, в которой **T потоков-водителей
одновременно записывают завершённые поездки в общую историю**, проверяет, что ни одна запись не
потеряна, и строит отчёт: выручка по водителям, средняя цена по тарифу, топ-3 водителя по числу
поездок.

* Java **27** 
* Maven, JUnit 5, Spotless (google-java-format), Checkstyle (`config/checkstyle.xml`)
* Логирование — `java.util.logging`, настраивается в коде (`LogSetup`): консоль + файл `taxi.log`
* GitHub: https://github.com/Kirikoni/taxi-orders

## Как собрать и запустить

```
mvn spotless:apply
mvn clean verify            # checkstyle -> компиляция -> тесты -> spotless:check -> taxi.jar
java -jar target/taxi.jar
```

Параметры передаются как `ключ=значение`:

| ключ | по умолчанию | смысл |
|------|--------------|-------|
| input | data/rides.csv | файл истории поездок |
| drivers | 6 | T — число потоков-водителей |
| rides | 40 | поездок на одного водителя за смену |
| out | out | каталог для `report.txt` и `rides_after_shift.csv` |
| top | 3 | размер топа водителей |
| unsafe | false | `true` — история на обычном `ArrayList` (демонстрация потери записей) |

```
java -jar target/taxi.jar drivers=10 rides=100 top=5
java -jar target/taxi.jar unsafe=true drivers=8 rides=5000
```

## Входные данные

`data/rides.csv`, UTF-8, разделитель `;`, первая строка — заголовок:

```
id;driver;tariff;distance;price;timestamp
1;Гаврилов Сергей;COMFORT;27.8;1172;2026-11-01T06:15
```

* `tariff` — `ECONOMY`, `COMFORT`, `BUSINESS` (регистр не важен)
* `distance` — км, > 0; `price` — руб., > 0; `timestamp` — ISO `yyyy-MM-ddTHH:mm`

Строки с ошибками (не число, неизвестный тариф, несуществующая дата, пустой водитель, не 6 полей)
пропускаются: в лог пишется предупреждение с номером строки и причиной.

## Пакеты

| пакет | классы |
|-------|--------|
| `domain` | `Ride`, `Tariff` |
| `parsing` | `RideCsvParser`, `InvalidRideException` |
| `history` | `RideHistory`, `ConcurrentRideHistory`, `UnsafeRideHistory` |
| `simulation` | `DriverShift` (Runnable), `ShiftSimulator` |
| `stats` | `RideAnalytics`, `ReportPrinter` |
| `app` | `TaxiApp`, `LogSetup` |
