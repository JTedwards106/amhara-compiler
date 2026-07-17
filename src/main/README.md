Project Overview
Amhara is a high-level, general-purpose imperative programming language
. The system is implemented as a pure interpreter written in Java, utilizing a treewalk through an Abstract Syntax Tree (AST) to simulate the fetch-execute cycle of a virtual machine
.
Key Language Semantics
Paradigm: Imperative/Procedural
.
Scoping: Dynamic Scoping
.
Binding: Dynamic Type Binding (types are bound at the time of assignment)
.
Typing: Strongly Typed (runtime type checking)
. 2. System Architecture (The Pipeline)
The interpreter processes Amhara source code through three primary phases
:
Lexical Analysis (Scanner): Generated using JFlex. It breaks the raw character stream into terminal symbols (tokens) like LET, IDENTIFIER, and STRING_LITERAL
.
Syntax Analysis (Parser): Generated using CUP. It verifies that the token stream conforms to the EBNF grammar and constructs a hierarchical AST
.
Execution Engine (Interpreter): Performs a recursive treewalk of the AST. Each node implements an eval() method that executes the corresponding Java logic immediately
. 3. Directory Structure
The project is organized as a standard Maven project to manage dependencies and build phases
.
AmharaProject/
├── pom.xml # Maven configuration and dependencies (JavaFX, CUP Runtime)
├── src/
│ ├── main/
│ │ ├── jflex/
│ │ │ └── Amhara.jflex # Lexical specification (Regex for tokens)
│ │ ├── cup/
│ │ │ └── Amhara.cup # Grammar rules and AST construction logic
│ │ └── java/
│ │ ├── Main.java # JavaFX UI and Application Entry Point
│ │ ├── node/ # AST Node Class Hierarchy
│ │ │ ├── Node.java # Base Abstract Node
│ │ │ ├── StmtNode.java # Base for Statements
│ │ │ ├── ExprNode.java # Base for Expressions
│ │ │ ├── ProgramNode.java # Root of the AST
│ │ │ ├── StmtListNode.java # Sequences of commands
│ │ │ ├── TryCatchNode.java # Exception handling logic
│ │ │ └── RunEnv.java # Runtime Environment (Symbol Table)
│ │ └── grammar/ # (Generated) JFlex/CUP Java classes
│ │ ├── Yylex.java
│ │ ├── parser.java
│ │ └── sym.java
└── target/ # Compiled .class files and Executable JAR 4. Core Components
A. The Lexer (Amhara.jflex)
Utilizes regular expressions to identify keywords (let, try, display) and complex tokens (Identifiers, Numbers, String Literals)
.
B. The Parser (Amhara.cup)
Enforces PEMDAS operator precedence by layering grammar rules into Expressions, Terms, and Factors
. It translates high-level Amhara constructs into Java objects (AST Nodes).
C. The Interpreter (eval() Treewalk)
Execution begins at the ProgramNode.
State Management: The RunEnv class uses a HashMap to store variable names and their current values, facilitating dynamic binding
.
Control Flow: Statement lists are executed sequentially. If an error occurs (e.g., division by zero), the Java-native try...catch in TryCatchNode.java redirects execution to the Amhara catch block
.
D. The User Interface (Main.java)
A JavaFX mini-IDE providing [Conversation]:
A Code Area for script entry.
A Console for output (redirection of display results).
Error Feedback: Specific reporting for syntax errors (line/column) and runtime exceptions
. 5. Build and Execution Instructions
Prerequisites
Java JDK 11 or higher.
Apache Maven.
JFlex.jar and java_cup.jar in the library path
.
Building the System
Generate Scanner/Parser:
java -jar JFlex.jar Amhara.jflex
java -jar java_cup.jar Amhara.cup
Compile with Maven:
mvn clean compile
Running the IDE
Invoke the main class: mvn javafx:run
Input the mandatory sample program into the IDE to verify functionality:
