# LL(1) Predictive Parser

## Compiler Construction — Assignment 02 (CS4031)

### Team Members
| Name | Roll Number |
|------|-------------|
| Member 1 | XXXX |
| Member 2 | XXXX |

**Section:** XX

---

### Overview
A complete LL(1) Predictive Parser that reads Context-Free Grammars from files, performs grammar transformations (left factoring and both direct and indirect left recursion removal), computes FIRST and FOLLOW sets, constructs an LL(1) parsing table with conflict detection, and parses input strings using a custom stack-based predictive parsing algorithm with panic-mode error recovery and parse tree generation.

---

### Project Structure
```
compiler_assignment2_2026/
├── src/
│   ├── Main.java           - Entry point, orchestrates all components
│   ├── Grammar.java        - CFG reading (@/epsilon), left factoring, LRR (direct + indirect)
│   ├── FirstFollow.java    - FIRST and FOLLOW set computation (fixed-point)
│   ├── Parser.java         - LL(1) table construction + stack-based parsing
│   ├── Stack.java          - Custom array-based stack (no java.util.Stack)
│   ├── Tree.java           - Parse tree node + ASCII display
│   └── ErrorHandler.java   - Error detection + panic-mode recovery
├── input/
│   ├── grammar1.txt        - Simple grammar (Start -> First Second)
│   ├── grammar2.txt        - Expression grammar with direct left recursion
│   ├── grammar3.txt        - If-then-else grammar requiring left factoring
│   ├── grammar4.txt        - Indirect left recursion test grammar
│   ├── grammar1_valid.txt  - Valid strings for grammar1
│   ├── grammar1_errors.txt - Error strings for grammar1
│   ├── grammar1_edge_cases.txt
│   ├── grammar2_valid.txt  - 5 valid expression strings
│   ├── grammar2_errors.txt - 5 strings with syntax errors
│   ├── grammar2_edge_cases.txt
│   ├── grammar3_valid.txt  - Valid if-then-else strings
│   ├── grammar3_errors.txt
│   ├── grammar3_edge_cases.txt
│   ├── grammar4_valid.txt  - Strings for indirect LRR test
│   ├── grammar4_errors.txt
│   └── grammar4_edge_cases.txt
├── output/                 - All generated output files (see below)
├── bin/                    - Compiled .class files
└── README.md
```

---

### Features Implemented

**Part 1: Grammar Transformation and Table Construction**
- Read CFG from file (`epsilon` or `@` both accepted as empty string)
- Multi-character non-terminal names required (Expr, Term, Factor — NOT E, T, F)
- Left Factoring (longest common prefix, repeated until no change)
- Direct left recursion removal (`A -> A alpha | beta`)
- **Indirect left recursion removal** (standard algorithm: NT ordering + substitution)
- FIRST set computation (fixed-point iteration, handles epsilon chaining)
- FOLLOW set computation (fixed-point iteration, all 3 rules)
- LL(1) Parsing Table with explicit conflict detection and verdict message

**Part 2: Stack-Based Parsing**
- Custom array-based `Stack` class (not `java.util.Stack`)
- Stack initialized with `[StartSymbol, $]`
- Step-by-step trace table (Step | Stack | Input | Action)
- Panic-mode error recovery (skip to FOLLOW set sync token)
- Parse trees built during parsing, displayed with ASCII art
- Parse trees generated for every accepted string
- `(epsilon)` shown for epsilon leaf nodes in the tree display

---

### How to Compile and Run

**From project root (PowerShell on Windows):**
```powershell
javac -d bin src\*.java
cd bin
java Main
```

**Run all 4 grammars (default, no arguments):**
```powershell
cd bin
java Main
```

**Run a specific grammar:**
```powershell
cd bin
java Main ..\input\grammar2.txt
java Main ..\input\grammar1.txt
java Main ..\input\grammar4.txt
```

**From bash/Linux:**
```bash
javac -d bin src/*.java
cd bin && java Main
```

---

### Grammar File Format
```
NonTerminal -> symbol1 symbol2 | symbol3 symbol4
```
- **Non-terminals**: multi-character names starting with uppercase (`Expr`, `Term`, `Factor`)
- **Terminals**: lowercase words or symbols (`id`, `+`, `*`, `(`, `)`)
- **Epsilon**: use `epsilon` or `@`
- **Alternatives**: separated by `|`
- **Symbols**: separated by spaces
- **Comments**: lines starting with `//` are ignored

**Example (grammar2.txt):**
```
Expr -> Expr + Term | Term
Term -> Term * Factor | Factor
Factor -> ( Expr ) | id
```

---

### Input String File Format
- One input string per line
- Tokens space-separated
- `$` end-of-input marker appended automatically
- Blank lines and lines starting with `//` are skipped

---

### Output Files (in `output/`)

**Required combined files:**

| File | Contents |
|------|----------|
| `grammar_transformed.txt` | Grammar after left factoring + LRR (all grammars) |
| `first_follow_sets.txt`   | FIRST and FOLLOW sets (all grammars) |
| `parsing_table.txt`       | LL(1) parsing tables (all grammars) |
| `parsing_trace1.txt`      | Parsing step traces — first half |
| `parsing_trace2.txt`      | Parsing step traces — second half |
| `parse_trees.txt`         | ASCII parse trees for accepted strings |

**Per-grammar files** also generated: `grammarN_transformed.txt`, `grammarN_first_follow.txt`, `grammarN_parsing_table.txt`, `grammarN_trace1.txt`, `grammarN_trace2.txt`, `grammarN_parse_trees.txt`

---

### Test Grammars

| Grammar | Purpose | LL(1)? |
|---------|---------|--------|
| grammar1 | Simple grammar, tests FIRST/FOLLOW with epsilon | Yes |
| grammar2 | Expression grammar, tests direct left recursion removal | Yes |
| grammar3 | If-then-else, tests left factoring; dangling-else ambiguity | No (conflict detected and reported) |
| grammar4 | **Indirect left recursion test** (Assignment PDF Section 7) | No (conflicts expected — grammar inherently ambiguous after LRR) |

---

### Known Limitations
- Grammar4 produces LL(1) conflicts after transformation (expected — this grammar is inherently non-LL(1); it tests the indirect left recursion removal algorithm)
- Grammar3 has the classic dangling-else LL(1) conflict which is correctly detected and reported

---

### Language
- **Language**: Java (JDK 8+)
- **No external libraries** or parser generators used
- Custom `Stack` implementation (array-based, resizable, no `java.util.Stack`)
