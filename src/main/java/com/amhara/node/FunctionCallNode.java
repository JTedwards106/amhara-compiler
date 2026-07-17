package com.amhara.node;

public class FunctionCallNode extends ExprNode {
  private final String id;
  private final StmtListNode args;

  public FunctionCallNode(String id, StmtListNode args) {
    this.id = id;
    this.args = args;
  }

  @Override
  public Object eval(RunEnv env) {
    return env.callFunction(id, args.getArgs());
  }
}
