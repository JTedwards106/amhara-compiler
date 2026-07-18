package com.amhara.node;

public class NegateNode extends ExprNode {
  private final ExprNode operand;

  public NegateNode(ExprNode operand) {
    this.operand = operand;
  }

  @Override
  public Object eval(RunEnv env) {
    int value = TypeCheck.asInteger(operand.eval(env), "Negation");
    try {
      return Math.negateExact(value);
    } catch (ArithmeticException ex) {
      throw new AmharaRuntimeException("Runtime Error: Arithmetic overflow during Negation.", ex);
    }
  }
}
