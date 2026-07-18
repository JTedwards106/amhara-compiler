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
    int dividend = TypeCheck.asInteger(left.eval(env), "Division");
    int divisor = TypeCheck.asInteger(right.eval(env), "Division");
    if (divisor == 0) {
      throw new AmharaRuntimeException("Error: Division by zero attempted but not allowed");
    }
    return dividend / divisor;
  }
}
