package ru.taxi.orders.parsing;

/** Строка файла поездок не соответствует формату. */
public class InvalidRideException extends Exception {

  private static final long serialVersionUID = 1L;

  private final int lineNumber;

  public InvalidRideException(int lineNumber, String message, Throwable cause) {
    super("строка " + lineNumber + ": " + message, cause);
    this.lineNumber = lineNumber;
  }

  public int getLineNumber() {
    return lineNumber;
  }
}
