# Amhara Compiler

A custom imperative programming language and interpreter, built for **CIT4004 — Analysis of Programming Languages** at the University of Technology, Jamaica.

Amhara is a general-purpose, high-level, imperative language supporting variable declarations, arithmetic expressions, functions, `try`/`catch` error handling, and console output. This repository contains its lexer, parser, tree-walking interpreter, and a desktop GUI for writing and running Amhara programs.

**Team:** Shemar Darien · Andie Spencer · Chanaya Gayle · Kayode Loney · Justin Edwards
**Lecturer:** Christine Anuli

---

## Features

- **Lexer** — generated with [JFlex](https://jflex.de/) (`amhara.jflex`)
- **Parser** — generated with [CUP](https://github.com/vbmacher/cup) (`amhara.cup`), producing an AST of `Node` subclasses
- **Interpreter** — tree-walking evaluator (`com.amhara.node.*`) with lexical scoping via `RunEnv`
- **Descriptive error handling:**
  - Syntax errors (`AmharaSyntaxException`) — reports the exact line and offending token
  - Runtime errors (`AmharaRuntimeException`) — division by zero, undefined variables, arithmetic overflow, wrong argument count, etc.
  - Caught inside the language via `try`/`catch` blocks in Amhara source itself
- **Desktop GUI** (`amharagui.java`, Swing) with four tabs:
  - **Tokens** — live token stream from the lexer
  - **AST** — the parsed syntax tree, rendered as a connector-style diagram
  - **LLM Output** — Google Gemini's independent prediction of the program's output, for sanity-checking the interpreter's behavior
  - **Console / Errors** — actual program output, plus formatted syntax/runtime error messages

## Language Overview

```amhara
let A = 20
let B = 40
let C = A + B * B

try
  let D = C / 0
catch
  display "Error: Division by zero attempted but not allowed."
  display "The result is " C
end
```

See `App.java`'s `SAMPLE_1` / `SAMPLE_2` (or the GUI's **Samples** menu) for more examples, including functions and scope/shadowing demonstrations.

### Grammar (EBNF)

```
Program       ::= Statement { Statement }
Statement     ::= Declaration | Assignment | OutputStmt | TryCatchStmt
                 | FunctionDecl | FunctionCall | ReturnStmt
Declaration   ::= "let" Identifier "=" Expression
Assignment    ::= Identifier "=" Expression
OutputStmt    ::= "display" Expression { Expression }
TryCatchStmt  ::= "try" Statement { Statement } "catch" Statement { Statement } "end"
FunctionDecl  ::= "function" Identifier "(" [ ParamList ] ")" Statement { Statement } "end"
FunctionCall  ::= Identifier "(" [ ArgList ] ")"
ReturnStmt    ::= "return" [ Expression ]
Expression    ::= Term { ( "+" | "-" ) Term }
Term          ::= Factor { ( "*" | "/" ) Factor }
Factor        ::= Number | StringLiteral | Identifier | FunctionCall | "(" Expression ")"
```

Full grammar, token list, and regular expressions are in the project report.

## Requirements

- **JDK 21+**
- **Maven 3.8+**
- A **Gemini API key** (only required for the GUI's "LLM Output" tab — see below)

## Setup

### 1. Clone and build

```powershell
git clone https://github.com/JTedwards106/amhara-compiler.git
cd amhara-compiler
mvn clean install
```

This runs JFlex and CUP to generate `Yylex.java` / `parser.java` / `sym.java` into `target/generated-sources`, then compiles everything.

### 2. Set your Gemini API key

The GUI's "LLM Output" tab calls the [Gemini API](https://aistudio.google.com/apikey) to independently predict a program's output, as a sanity check against the interpreter's actual result. It reads the key from an environment variable — **never commit a key into source**.

```powershell
setx GEMINI_API_KEY "your-key-here"
```

Restart your terminal/IDE afterwards so the new variable is picked up. Verify with:

```powershell
echo $env:GEMINI_API_KEY
```

If unset, the LLM Output tab will show an error but the rest of the app (lexing, parsing, running, Tokens/AST tabs) works normally without it.

### 3. Run

**Swing GUI** (`amharagui.java` — Tokens/AST/LLM Output/Console tabs):

```powershell
mvn clean compile
java -cp "target\classes;%USERPROFILE%\.m2\repository\com\github\vbmacher\java-cup-runtime\11b-20160615-3\java-cup-runtime-11b-20160615-3.jar" com.amhara.amharagui
```

**JavaFX GUI** (`App.java`):

```powershell
mvn clean javafx:run
```

> **Note:** always run `mvn clean compile` (or `install`) after editing `amhara.jflex`, `amhara.cup`, or any `node` class, *before* running from an IDE's Run button. The generated lexer/parser sources only exist after a Maven build, and IDEs can otherwise compile against stale or missing generated code.

## Project Structure

```
src/main/java/com/amhara/
├── App.java                   # JavaFX entry point
├── amharagui.java             # Swing entry point (Tokens/AST/LLM/Console GUI)
├── grammar/
│   ├── amhara.jflex           # Lexer specification
│   ├── amhara.cup             # Grammar + parser actions
│   ├── AmharaSyntaxException.java
│   └── TokenLister.java       # Token stream for the GUI's "Tokens" tab
└── node/
    ├── Node.java, StmtNode.java, ExprNode.java   # AST base types
    ├── ProgramNode, DeclarationNode, AssignmentNode, ...
    ├── RunEnv.java             # Variable/function scope
    ├── AmharaRuntimeException.java
    └── AstPrinter.java         # Renders any AST for the GUI's "AST" tab
```

## Known Warnings

Running `mvn clean install` may print CUP shift/reduce conflict warnings (e.g. around `FunctionCall` vs. a bare `Identifier`). These are expected, resolved automatically in favor of shifting, and do not affect correctness.

## Troubleshooting

| Symptom | Cause |
|---|---|
| `duplicate class: com.amhara.grammar.parser` | Stale generated files committed under `src/main/java` — delete them, keep only `target/generated-sources` copies |
| `package java_cup.runtime is not visible` | A leftover `module-info.java` conflicting with an automatic-module jar — remove `module-info.java` |
| `JavaFX runtime components are missing` | Run via `mvn javafx:run`, not a bare `java` command |
| IDE shows red squiggles but `mvn clean install` succeeds | IDE's Java language server hasn't reloaded the generated-sources folders — reload/restart it |
