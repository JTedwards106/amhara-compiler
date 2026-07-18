package com.amhara.node;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class OutputStmtNode extends StmtNode {
  private final List<ExprNode> expressions;

  public OutputStmtNode(List<ExprNode> expressions) {
    this.expressions = new ArrayList<>(expressions);
  }

  public void addExpression(ExprNode expression) {
    expressions.add(expression);
  }

  public List<ExprNode> getExpressions() {
    return Collections.unmodifiableList(expressions);
  }

  @Override
  public Object eval(RunEnv env) {
    StringBuilder output = new StringBuilder();
    for (ExprNode expression : expressions) {
      output.append(expression.eval(env));
    }
    System.out.println(output);
    return null;
  }
}
