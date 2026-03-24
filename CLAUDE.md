# Compiler Construction - Assignment 02: LL(1) Predictive Parser

## Project Location
`D:\compiler_assignment2_2026`

## What This Project Is
A complete LL(1) Predictive Parser written in Java for Compiler Construction course (CS4031). This is Assignment 02. Assignment 01 was a DFA-based Lexical Analyzer (in a separate repo: https://github.com/MoazzamHafeez1093/compiler_construction.git).

## Language & Build
- **Language**: Java (JDK 8+)
- **Shell**: User uses PowerShell on Windows (NOT bash). NEVER use `&&` chaining.

### PowerShell Commands (run from D:\compiler_assignment2_2026)
```powershell
mkdir -Force bin
javac -d bin src/*.java
cd bin
java Main                          # runs grammar2 (default)
java Main ..\input\grammar1.txt    # runs grammar1
java Main ..\input\grammar2.txt    # runs grammar2
java Main ..\input\grammar3.txt    # runs grammar3
cd ..                              # go back to project root
```

## Project Structure
```
src/
  Main.java           - Entry point, processes all 3 grammars
  Grammar.java        - CFG reading, left factoring, left recursion removal (direct + indirect)
  FirstFollow.java    - FIRST and FOLLOW set computation (fixed-point iteration)
  Parser.java         - LL(1) table construction + stack-based predictive parsing
  Stack.java          - Custom array-based stack (no java.util.Stack allowed)
  Tree.java           - Parse tree node + ASCII pretty-print display
  ErrorHandler.java   - Error detection + panic-mode recovery
input/
  grammar1.txt              - Simple grammar (Start -> First Second)
  grammar2.txt              - Expression grammar with left recursion
  grammar3.txt              - If-then-else grammar (left factoring + dangling else)
  grammar1_valid.txt        - Valid inputs for grammar1 (tokens: a, b)
  grammar1_errors.txt       - Error inputs for grammar1
  grammar1_edge_cases.txt   - Edge cases for grammar1
  grammar2_valid.txt        - 5 valid expression strings
  grammar2_errors.txt       - 5 strings with deliberate errors
  input_edge_cases.txt      - 4 expression edge cases (fallback for grammar2)
  grammar3_valid.txt        - Valid if/then/else statements
  grammar3_errors.txt       - Malformed statements
  grammar3_edge_cases.txt   - Nested if-then-else edge cases
output/
  grammar_transformed_grammar*.txt  - Transformed grammars (per grammar)
  first_follow_grammar*.txt         - FIRST and FOLLOW sets (per grammar)
  parsing_table_grammar*.txt        - LL(1) parsing tables (per grammar)
  parsing_trace_grammar*_1.txt      - First half of parsing traces (per grammar)
  parsing_trace_grammar*_2.txt      - Second half of parsing traces (per grammar)
  parse_trees_grammar*.txt          - Parse trees (per grammar)
bin/                  - Compiled .class files
```

## Features Implemented
1. Read CFG from file (multi-character non-terminal names)
2. Left Factoring (longest common prefix)
3. Left Recursion Removal (both direct AND indirect - standard algorithm with NT ordering)
4. FIRST set computation (fixed-point)
5. FOLLOW set computation (fixed-point)
6. LL(1) Parsing Table construction with conflict detection
7. Custom Stack (array-based, resizable)
8. Stack-based predictive parsing with step-by-step trace table
9. Panic-mode error recovery (skip to FOLLOW set synchronizing tokens)
10. Parse tree generation with ASCII art display (box-drawing characters)

## Key Design Decisions
- Non-terminals use multi-char names: `Expr`, `Term`, `Factor` (not `E`, `T`, `F`)
- New non-terminals from transformations use `Prime` suffix: `ExprPrime`, `TermPrime`
- Epsilon is represented as the literal string `"epsilon"` in grammar files and internally
- The parser auto-detects base directory (works from both project root and bin/)
- Grammar file format: `NonTerminal -> sym1 sym2 | sym3 sym4`

## Testing Status (ALL VERIFIED CORRECT)
**Grammar1** (simple, no transformations needed):
- FIRST(Start)={a,b}, FIRST(First)={a,epsilon}, FIRST(Second)={b} ✓
- FOLLOW(Start)={$}, FOLLOW(First)={b}, FOLLOW(Second)={$} ✓
- Parsing table correct, "a b" and "b" ACCEPTED ✓

**Grammar2** (expression, direct left recursion on Expr and Term):
- Left recursion removed: Expr->Term ExprPrime, ExprPrime->+Term ExprPrime|epsilon ✓
- FIRST/FOLLOW sets all correct ✓
- 5/5 valid inputs ACCEPTED with correct parse trees ✓
- 5/5 error inputs detected with panic-mode recovery ✓
- 4/4 edge cases parsed correctly ✓

**Grammar3** (if-then-else, needs left factoring):
- Left factoring applied: Stmt->if Cond then Stmt StmtPrime|assign ✓
- LL(1) conflict correctly detected at M[StmtPrime][else] (dangling else) ✓
- 3/3 valid inputs ACCEPTED with correct parse trees ✓
- 4/4 error inputs detected with panic-mode recovery ✓

**Output files**: 6 files per grammar (18 total) all generated in output/ ✓

## Previous Assignment Reference
Assignment 01: DFA-based Lexical Analyzer for SimpleLang
- Repo: https://github.com/MoazzamHafeez1093/compiler_construction.git
- Language: Java
- Files: ManualScanner.java, Token.java, TokenType.java, SymbolTable.java, ErrorHandler.java
