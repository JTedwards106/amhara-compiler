package com.amhara.node;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class StmtListNode extends Node {
  private final ArrayList<StmtNode> statements = new ArrayList<>();
  private final ArrayList<String> params = new ArrayList<>();
  private final ArrayList<ExprNode> args = new ArrayList<>();

  public StmtListNode() {
  }

  public void addStatement(StmtNode statement) {
    if (statement != null) {
      statements.add(statement);
    }
  }

  public void addParam(String id) {
    params.add(id);
  }

  public void addArg(ExprNode expression) {
    args.add(expression);
  }

  public List<String> getParams() {
    return Collections.unmodifiableList(params);
  }

  public List<ExprNode> getArgs() {
    return Collections.unmodifiableList(args);
  }

  @Override
  public Object eval(RunEnv env) {
    Object lastValue = null;
    for (StmtNode statement : statements) {
      lastValue = statement.eval(env);
    }
    return lastValue;
  }
}
