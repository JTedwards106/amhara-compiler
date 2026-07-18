package com.amhara.node;

public final class TypeCheck {
  private TypeCheck() {
  }

  public static int asInteger(Object value, String operation) {
    if (!(value instanceof Integer)) {
      throw new AmharaRuntimeException("Semantic Error: " + operation
          + " requires numeric operands, got " + describeType(value) + ".");
    }
    return (Integer) value;
  }

  private static String describeType(Object value) {
    if (value instanceof String) {
      return "string";
    }
    if (value instanceof Integer) {
      return "number";
    }
    if (value == null) {
      return "null";
    }
    return value.getClass().getSimpleName();
  }
}
