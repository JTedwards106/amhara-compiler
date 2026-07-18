package com.amhara.node;

import java.util.HashMap;
import java.util.List;

public class RunEnv {
  private final HashMap<String, Object> variables = new HashMap<>();
  private final HashMap<String, FunctionDef> functions = new HashMap<>();
  private final RunEnv parent;

  public RunEnv() {
    this(null);
  }

  public RunEnv(RunEnv parent) {
    this.parent = parent;
  }

  public void declareVariable(String name, Object value) {
    variables.put(name, value);
  }

  public void assignVariable(String name, Object value) {
    if (variables.containsKey(name)) {
      variables.put(name, value);
      return;
    }
    if (parent != null) {
      parent.assignVariable(name, value);
      return;
    }
    throw new AmharaRuntimeException("Semantic Error: Variable '" + name + "' is undefined.");
  }

  public Object getVariable(String name) {
    if (variables.containsKey(name)) {
      return variables.get(name);
    }
    if (parent != null) {
      return parent.getVariable(name);
    }
    throw new AmharaRuntimeException("Semantic Error: Variable '" + name + "' is undefined.");
  }

  public void defineFunction(String name, List<String> params, StmtListNode body) {
    functions.put(name, new FunctionDef(params, body));
  }

  private FunctionDef getFunction(String name) {
    if (functions.containsKey(name)) {
      return functions.get(name);
    }
    if (parent != null) {
      return parent.getFunction(name);
    }
    throw new AmharaRuntimeException("Semantic Error: Function '" + name + "' is undefined.");
  }

  public Object callFunction(String name, List<ExprNode> argExprs) {
    FunctionDef function = getFunction(name);
    if (function.params.size() != argExprs.size()) {
      throw new AmharaRuntimeException("Semantic Error: Function '" + name + "' expected "
          + function.params.size() + " argument(s) but received " + argExprs.size() + ".");
    }

    RunEnv callEnv = new RunEnv(this);
    for (int i = 0; i < function.params.size(); i++) {
      callEnv.declareVariable(function.params.get(i), argExprs.get(i).eval(this));
    }

    try {
      function.body.eval(callEnv);
      return null;
    } catch (ReturnSignal signal) {
      return signal.getValue();
    }
  }

  private static final class FunctionDef {
    private final List<String> params;
    private final StmtListNode body;

    private FunctionDef(List<String> params, StmtListNode body) {
      this.params = params;
      this.body = body;
    }
  }
}
