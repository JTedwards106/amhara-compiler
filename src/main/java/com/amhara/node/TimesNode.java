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
    return (Integer) left.eval(env) * (Integer) right.eval(env);
  }
}
