package com.amhara.node;

public class ExprStmtNode extends StmtNode {
  private final ExprNode expr;

  public ExprStmtNode(ExprNode expr) {
    this.expr = expr;
  }

  @Override
  public Object eval(RunEnv env) {
    return expr.eval(env);
  }
}
