package com.amhara.node;

public class AssignmentNode extends StmtNode {
  private final String id;
  private final ExprNode expr;

  public AssignmentNode(String id, ExprNode expr) {
    this.id = id;
    this.expr = expr;
  }

  @Override
  public Object eval(RunEnv env) {
    env.assignVariable(id, expr.eval(env));
    return null;
  }
}
