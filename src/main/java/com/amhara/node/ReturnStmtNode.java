package com.amhara.node;

public class ReturnStmtNode extends StmtNode {
  private final ExprNode expr;

  public ReturnStmtNode(ExprNode expr) {
    this.expr = expr;
  }

  @Override
  public Object eval(RunEnv env) {
    Object value = expr != null ? expr.eval(env) : null;
    throw new ReturnSignal(value);
  }
}
