package com.amhara.node;

import java.util.ArrayList;

public class ProgramNode extends Node {
  private StmtListNode statements;

  public ProgramNode(StmtListNode sl) {
    this.statements = sl;
  }

  @Override
  public Object eval(RunEnv env) {
    return statements.eval(env);
  }

}