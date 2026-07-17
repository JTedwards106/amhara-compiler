package com.amhara.node;

public class DivideNode extends ExprNode {
  private final ExprNode left;
  private final ExprNode right;

  public DivideNode(ExprNode left, ExprNode right) {
    this.left = left;
    this.right = right;
  }

  @Override
  public Object eval(RunEnv env) {
    int divisor = (Integer) right.eval(env);
    if (divisor == 0) {
      throw new ArithmeticException("Division by zero");
    }
    return (Integer) left.eval(env) / divisor;
  }
}
