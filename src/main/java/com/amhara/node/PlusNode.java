package com.amhara.node;

public class PlusNode extends ExprNode {
  private ExprNode left, right;

  public PlusNode(ExprNode l, ExprNode r) {
    this.left = l;
    this.right = r;
  }

  @Override
  public Object eval(RunEnv env) {
    return (Integer) left.eval(env) + (Integer) right.eval(env);
  }
}