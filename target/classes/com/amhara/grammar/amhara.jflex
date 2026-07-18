/* User Section: Package and Imports */
package com.amhara.grammar;
import java_cup.runtime.*;
import java.io.*;

%%

/* Options and Declarations Section */
%public
%class Yylex
%cup
%line
%char

%{
  /* Helper method to create a Symbol for CUP */
  private Symbol symbol(int type) {
    return new Symbol(type, (int) yyline, (int) yychar);
  }

  private Symbol symbol(int type, Object value) {
    return new Symbol(type, (int) yyline, (int) yychar, value);
  }
%}

/* Macro Definitions for Tokens [1, 2] */
Identifier     = [a-zA-Z_][a-zA-Z0-9_]*
Number         = [0-9]+
StringLiteral  = \"[^\"]*\"
Comment        = --.*
Whitespace     = [ \t\n\r]+

%%

/* Rules Section: Keywords and Symbols [1, 2, 12] */

<YYINITIAL> {
  /* Keywords */
  "let"          { return symbol(sym.LET); }
  "function"     { return symbol(sym.FUNCTION); }
  "end"          { return symbol(sym.END); }
  "return"       { return symbol(sym.RETURN); }
  "display"      { return symbol(sym.DISPLAY); }
  "try"          { return symbol(sym.TRY); }
  "catch"        { return symbol(sym.CATCH); }

  /* Operators */
  "="            { return symbol(sym.ASSIGN); }
  "+"            { return symbol(sym.PLUS); }
  "-"            { return symbol(sym.MINUS); }
  "*"            { return symbol(sym.MULT); }
  "/"            { return symbol(sym.DIV); }

  /* Delimiters */
  "("            { return symbol(sym.LPAREN); }
  ")"            { return symbol(sym.RPAREN); }
  ","            { return symbol(sym.COMMA); }

  /* Complex Tokens with Values */
  {Identifier}   { return symbol(sym.IDENTIFIER, yytext()); }
  {Number}       { return symbol(sym.NUMBER, Integer.parseInt(yytext())); }
  {StringLiteral} { 
                    /* Remove leading and trailing quotes from the string [13] */
                    String str = yytext().substring(1, yytext().length() - 1);
                    return symbol(sym.STRING_LITERAL, str); 
                  }

  /* Ignored Patterns */
  {Comment}      { /* Skip single-line comments [2, 14] */ }
  {Whitespace}   { /* Skip whitespace [2, 15] */ }

  /* Error Handling */
  .              { System.err.println("Lexical Error: line " + (yyline+1) + ", column " + (yychar+1) + " - illegal character <" + yytext() + ">"); }
}