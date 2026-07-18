package com.amhara.node;

public class FunctionCallStmtNode extends StmtNode {
  private final String id;
  private final StmtListNode args;

  public FunctionCallStmtNode(String id, StmtListNode args) {
    this.id = id;
    this.args = args;
  }

  @Override
  public Object eval(RunEnv env) {
    env.callFunction(id, args.getArgs());
    return null;
  }
}
