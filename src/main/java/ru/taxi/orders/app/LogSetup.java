package ru.taxi.orders.app;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Formatter;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/** Программная настройка java.util.logging: консоль (INFO+) и файл taxi.log (все уровни). */
final class LogSetup {

  private LogSetup() {}

  /** Однострочный формат: время, уровень, поток, логгер, сообщение. */
  static final class OneLineFormatter extends Formatter {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    @Override
    public String format(LogRecord r) {
      String text =
          String.format(
              "%s %-7s (%s) %s: %s%n",
              LocalTime.now().format(TIME),
              r.getLevel().getName(),
              Thread.currentThread().getName(),
              r.getLoggerName(),
              formatMessage(r));
      if (r.getThrown() != null) {
        text += "    причина: " + r.getThrown() + System.lineSeparator();
      }
      return text;
    }
  }

  static void init(String logFile) {
    Logger root = Logger.getLogger("");
    for (Handler h : root.getHandlers()) {
      root.removeHandler(h);
    }
    Formatter formatter = new OneLineFormatter();
    ConsoleHandler console = new ConsoleHandler();
    console.setLevel(Level.INFO);
    console.setFormatter(formatter);
    root.addHandler(console);
    try {
      FileHandler file = new FileHandler(logFile, false);
      file.setEncoding("UTF-8");
      file.setLevel(Level.ALL);
      file.setFormatter(formatter);
      root.addHandler(file);
    } catch (IOException e) {
      root.warning("файл лога недоступен: " + e.getMessage());
    }
    root.setLevel(Level.INFO);
  }
}
