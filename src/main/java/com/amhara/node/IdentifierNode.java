package com.amhara.node;

public class IdentifierNode extends ExprNode {
  private final String id;

  public IdentifierNode(String id) {
    this.id = id;
  }

  @Override
  public Object eval(RunEnv env) {
    return env.getVariable(id);
  }
}
