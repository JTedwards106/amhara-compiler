package com.amhara.node;

public class DeclarationNode extends StmtNode {
  private String id;
  private ExprNode expr;

  public DeclarationNode(String id, ExprNode e) {
    this.id = id;
    this.expr = e;
  }

  @Override
  public Object eval(RunEnv env) {
    Object value = expr.eval(env);
    env.setVariable(id, value); // Type is bound at assignment [3]
    return null;
  }
}