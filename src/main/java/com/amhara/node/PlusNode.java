package com.amhara.node;

public class PlusNode extends ExprNode {
  private ExprNode left, right;

  public PlusNode(ExprNode l, ExprNode r) {
    this.left = l;
    this.right = r;
  }

  @Override
  public Object eval(RunEnv env) {
    int leftValue = TypeCheck.asInteger(left.eval(env), "Addition");
    int rightValue = TypeCheck.asInteger(right.eval(env), "Addition");
    try {
      return Math.addExact(leftValue, rightValue);
    } catch (ArithmeticException ex) {
      throw new AmharaRuntimeException("Runtime Error: Arithmetic overflow during Addition.", ex);
    }
  }
}