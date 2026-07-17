package com.amhara.node;

public class NegateNode extends ExprNode {
  private final ExprNode operand;

  public NegateNode(ExprNode operand) {
    this.operand = operand;
  }

  @Override
  public Object eval(RunEnv env) {
    return -(Integer) operand.eval(env);
  }
}
