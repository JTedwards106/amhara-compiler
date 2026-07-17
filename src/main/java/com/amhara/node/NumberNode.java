package com.amhara.node;

public class NumberNode extends ExprNode {
  private Integer value;

  public NumberNode(Integer v) {
    this.value = v;
  }

  @Override
  public Object eval(RunEnv env) {
    return value;
  }
}