package com.amhara.node;

public class FunctionDeclNode extends StmtNode {
  private final String id;
  private final StmtListNode params;
  private final StmtListNode body;

  public FunctionDeclNode(String id, StmtListNode params, StmtListNode body) {
    this.id = id;
    this.params = params;
    this.body = body;
  }

  @Override
  public Object eval(RunEnv env) {
    env.defineFunction(id, params.getParams(), body);
    return null;
  }
}
