package com.amhara.node;

public class TimesNode extends ExprNode {
  private final ExprNode left;
  private final ExprNode right;

  public TimesNode(ExprNode left, ExprNode right) {
    this.left = left;
    this.right = right;
  }

  @Override
  public Object eval(RunEnv env) {
    int leftValue = TypeCheck.asInteger(left.eval(env), "Multiplication");
    int rightValue = TypeCheck.asInteger(right.eval(env), "Multiplication");
    try {
      return Math.multiplyExact(leftValue, rightValue);
    } catch (ArithmeticException ex) {
      throw new AmharaRuntimeException("Runtime Error: Arithmetic overflow during Multiplication.", ex);
    }
  }
}
