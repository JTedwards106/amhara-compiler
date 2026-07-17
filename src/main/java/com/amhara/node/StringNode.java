package com.amhara.node;

public class StringNode extends ExprNode {
  private final String value;

  public StringNode(String value) {
    this.value = value;
  }

  @Override
  public Object eval(RunEnv env) {
    return value;
  }
}
