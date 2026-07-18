package com.amhara.node;

public class AmharaRuntimeException extends RuntimeException {
  public AmharaRuntimeException(String message) {
    super(message);
  }

  public AmharaRuntimeException(String message, Throwable cause) {
    super(message, cause);
  }
}
