package com.amhara.grammar;

import java_cup.runtime.Symbol;

import java.io.StringReader;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lexes the given Amhara source and returns every token it produces, purely
 * for display purposes (the "Tokens" tab). This runs a separate Yylex
 * instance from the one CUP's parser uses to actually parse the program, so
 * it has no effect on parsing/execution.
 */
public final class TokenLister {

  private TokenLister() {
  }

  /** One lexed token, ready for display. */
  public static final class TokenInfo {
    public final String name;
    public final String lexeme;
    public final int line;

    TokenInfo(String name, String lexeme, int line) {
      this.name = name;
      this.lexeme = lexeme;
      this.line = line;
    }
  }

  /**
   * Runs the lexer over {@code source} and returns every token it emits,
   * including the trailing EOF token.
   */
  public static List<TokenInfo> listTokens(String source) throws Exception {
    Map<Integer, String> names = symbolNames();
    List<TokenInfo> tokens = new ArrayList<>();

    Yylex lexer = new Yylex(new StringReader(source));
    Symbol s;
    while ((s = lexer.next_token()) != null) {
      String name = names.getOrDefault(s.sym, "UNKNOWN(" + s.sym + ")");
      int line = s.left + 1;
      String lexeme = (s.value != null) ? s.value.toString() : "";
      tokens.add(new TokenInfo(name, lexeme, line));
      if ("EOF".equals(name)) {
        break;
      }
    }
    return tokens;
  }

  /**
   * Builds an {@code int constant -> field name} map from the sym class via
   * reflection.
   */
  private static Map<Integer, String> symbolNames() throws IllegalAccessException {
    Map<Integer, String> map = new LinkedHashMap<>();
    for (Field f : sym.class.getFields()) {
      if (f.getType() == int.class) {
        map.put(f.getInt(null), f.getName());
      }
    }
    return map;
  }
}