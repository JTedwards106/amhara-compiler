package com.amhara.node;

public class OutputStmtNode extends StmtNode {
  private ExprNode expr;

  public OutputStmtNode(ExprNode e) {
    this.expr = e;
  }

  @Override
  public Object eval(RunEnv env) {
    System.out.println(expr.eval(env)); // Outputs to console/UI [8]
    return null;
  }
}