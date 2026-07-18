package com.amhara.node;

public class MinusNode extends ExprNode {
  private final ExprNode left;
  private final ExprNode right;

  public MinusNode(ExprNode left, ExprNode right) {
    this.left = left;
    this.right = right;
  }

  @Override
  public Object eval(RunEnv env) {
    int leftValue = TypeCheck.asInteger(left.eval(env), "Subtraction");
    int rightValue = TypeCheck.asInteger(right.eval(env), "Subtraction");
    try {
      return Math.subtractExact(leftValue, rightValue);
    } catch (ArithmeticException ex) {
      throw new AmharaRuntimeException("Runtime Error: Arithmetic overflow during Subtraction.", ex);
    }
  }
}
