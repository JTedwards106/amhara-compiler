package com.amhara.node;

public class TryCatchNode extends StmtNode {
  private StmtListNode tryBlock, catchBlock;

  public TryCatchNode(StmtListNode t, StmtListNode c) {
    this.tryBlock = t;
    this.catchBlock = c;
  }

  @Override
  public Object eval(RunEnv env) {
    try {
      tryBlock.eval(env);
    } catch (ReturnSignal signal) {
      throw signal;
    } catch (RuntimeException e) {
      catchBlock.eval(env);
    }
    return null;
  }
}