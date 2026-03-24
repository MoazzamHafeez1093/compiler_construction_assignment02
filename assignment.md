## CS4031 - Compiler Construction

# Assignment 02

## LL(1) Parser Design & Implementation

### Spring 2026

```
Important Information
Deadline:As per GCR
Submission:RollNumber1-RollNumber2-Section.zip (e.g., 22i1234-22i5678-A.zip)
Language: C, C++, or Java (choose one)
```
## 1 Instructions

1. Work in thesame pairs as Assignment 1(groups cannot be changed)
2. Must be implemented inC, C++, or Java(choose one language for entire assignment)
3. Code must begeneric and reusable
4. No built-in compiler librariesallowed
5. Proper indentation, comments, and presentable output required
6. Plagiarism = ZERO marks
7. Submitonly .ZIP fileson Google Classroom
8. No email submissions accepted
9. Test thoroughly before submission

## 2 Assignment Overview

This assignment focuses onLL(1) Parser Design and Implementation. You will build a complete
LL(1) predictive parser that:

1. Reads a Context-Free Grammar (CFG) from a file
2. Transforms the grammar (left factoring and left recursion removal)
3. Computes FIRST and FOLLOW sets
4. Constructs an LL(1) parsing table
5. Parses input strings using the parsing table with a stack-based approach
6. Handles errors gracefully during parsing
7. Generates parse trees for accepted strings


## 3 Part 1: Grammar Transformation & Table Construction

### 3.1 Task 1.1: Input CFG

Input Format:
 Read CFG from a text file
 One production per line
 Format:NonTerminal -> production1 | production2 | ...
 Use->as arrow symbol
 Use|to separate alternatives
 Terminals: lowercase letters, operators, keywords
 Non-terminals: Multi-character names starting with uppercase (e.g., Expr, Term,
Factor)
 Single-character non-terminals (E, T, F, etc.) are NOT allowed
 Epsilon: useepsilonor@
Example Input File (grammar.txt):
Expr -> Expr + Term | Term
Term -> Term * Factor | Factor
Factor -> ( Expr ) | id

### 3.2 Task 1.2: Left Factoring

Purpose:Remove common prefixes to make grammar suitable for LL(1) parsing.
Algorithm:
 For productionA -> 1 | 2 | ... | n |
 Transform to:A -> A’ | andA’ -> 1 | 2 | ... | n
 Create new non-terminalA’(use prime notation)
 Repeat until no common prefixes remain
Output:Display the grammar after left factoring is applied.

### 3.3 Task 1.3: Left Recursion Removal

Purpose:Eliminate left recursion to prevent infinite loops in top-down parsing.
Direct Left Recursion:
 For productionA -> A1 | A2 | ... | An | 1 | 2 | ... | m
 Transform to:

- A -> 1A’ | 2A’ | ... | mA’
- A’ -> 1A’ | 2A’ | ... | nA’ | epsilon
Indirect Left Recursion:
 Order non-terminals: A1, A2, ..., An
 For i = 1 to n:
- For j = 1 to i-1:
* ReplaceAi -> Aj withAi -> 1 | 2 | ...
* whereAj -> 1 | 2 | ...
- Eliminate direct left recursion from Ai
Output:Display the grammar after left recursion removal.


### 3.4 Task 1.4: FIRST Set Computation

FIRST Set Rules:

1. If X is terminal: FIRST(X) ={X}
2. If X is non-terminal andX -> epsilon: add epsilon to FIRST(X)
3. IfX -> Y1Y2...Yn:
     Add FIRST(Y1) -{epsilon}to FIRST(X)
     If Y1 can derive epsilon, add FIRST(Y2) -{epsilon}
     Continue until a symbol that cannot derive epsilon
     If all Yi can derive epsilon, add epsilon to FIRST(X)
Output:Display FIRST sets for all non-terminals in tabular format.

### 3.5 Task 1.5: FOLLOW Set Computation

FOLLOW Set Rules:

1. Place$in FOLLOW(S) where S is start symbol
2. IfA -> B: add FIRST() -{epsilon}to FOLLOW(B)
3. IfA -> BorA -> Bwhere can derive epsilon:
     Add FOLLOW(A) to FOLLOW(B)
4. Repeat until no changes occur
    Output:Display FOLLOW sets for all non-terminals in tabular format.

### 3.6 Task 1.6: LL(1) Parsing Table Construction

Table Construction Algorithm:
For each productionA -> :

1. For each terminalain FIRST():
     AddA -> to M[A, a]
2. If epsilon is in FIRST():
     For each terminalbin FOLLOW(A):
     AddA -> to M[A, b]
     If$is in FOLLOW(A), addA -> to M[A,$]
Grammar is LL(1) if:Each entry M[A, a] has at most one production.
Output:
 Display complete LL(1) parsing table
 Rows: Non-terminals
 Columns: Terminals +$
 Indicate if grammar is LL(1) or not


## 4 Part 2: Stack-Based Parser Implementation

### 4.1 Task 2.1: Input String Processing

Input Format:
 Read from a text file
 Each line contains one input string to parse
 Tokens separated by spaces
 Only terminals from the grammar
Example Input File (input.txt):
id + id * id
( id + id ) * id
id * id + id

### 4.2 Task 2.2: Stack Implementation

Stack Setup:
 Initialize stack with$(bottom marker)
 Push start symbol on top of$
 Use array or linked list for stack implementation
 Implement push(), pop(), top(), isEmpty() operations

### 4.3 Task 2.3: Parsing Algorithm Implementation

LL(1) Parsing Algorithm:

1. Initialize: Stack = [$, S], Input pointer at first symbol
2. Let X = top of stack, a = current input symbol
3. Repeat until X =$and a =$:
     Case 1: X = a =$
       - Parsing successful, accept
     Case 2: X = a $
       - Pop X, advance input pointer
     Case 3: X is non-terminal
       - Look up M[X, a]
       - If M[X, a] ={X -¿ Y1Y2...Yn}:
          * Pop X
          * Push Yn, Yn-1, ..., Y1 (in reverse order)
          * Output production used
       - If M[X, a] is empty: ERROR
     Case 4: X is terminal but X a
       - ERROR
4. Update X and a for next iteration
    Display at Each Step:
 Step number
 Current stack contents (show from bottom to top)
 Remaining input string
 Action taken (match, expand with production, error)


### 4.4 Task 2.4: Error Handling & Recovery

Error Types to Detect:

1. Missing Symbol:Expected terminal not found
2. Unexpected Symbol:Terminal appears where not expected
3. Empty Table Entry:No production in M[X, a]
4. Premature End:Input ends but stack not empty
    Error Recovery Strategies:
    Panic Mode Recovery:
 Display error message with line number and position
 Pop stack symbols until synchronizing symbol found
 Synchronizing symbols: terminals in FOLLOW set of current non-terminal
 Skip input symbols until synchronizing symbol found
 Resume parsing
Error Production Method:
 Define error productions in parsing table for common mistakes
 Use specific error messages for different error types
 Continue parsing after inserting/deleting symbols
Minimum Requirements:
 Detect and display error with line number and column
 Show what was expected vs what was found
 Implement at least one recovery strategy
 Continue parsing to find multiple errors

### 4.5 Task 2.5: Parse Tree Generation

Parse Tree Requirements:

```
 Generate parse tree for successfully parsed strings
 Tree structure should show derivation steps
 Display tree in a readable format (text-based or graphical)
 Root: Start symbol
 Internal nodes: Non-terminals
 Leaves: Terminals
Display Options:
 Text-based tree (ASCII art)
 Preorder/Postorder traversal
 Indented text format
 DOT format for Graphviz (optional)
```

## 5 Example Execution

### 5.1 Example Grammar

Expr -> Expr + Term | Term
Term -> Term * Factor | Factor
Factor -> ( Expr ) | id

### 5.2 After Left Recursion Removal

Expr -> Term ExprPrime
ExprPrime -> + Term ExprPrime | epsilon
Term -> Factor TermPrime
TermPrime -> * Factor TermPrime | epsilon
Factor -> ( Expr ) | id

### 5.3 Sample Parsing Trace

Input:id + id $

Step | Stack | Input | Action
-----|--------------------------|------------|---------------------------
1 | $ Expr | id + id $ | Expr -> Term ExprPrime
2 | $ ExprPrime Term | id + id $ | Term -> Factor TermPrime
3 | $ ExprPrime TermPrime | id + id $ | Factor -> id
| Factor | |
4 | $ ExprPrime TermPrime id | id + id $ | Match id
5 | $ ExprPrime TermPrime | + id $ | TermPrime -> epsilon
6 | $ ExprPrime | + id $ | ExprPrime -> + Term
| | | ExprPrime
7 | $ ExprPrime Term + | + id $ | Match +
8 | $ ExprPrime Term | id $ | Term -> Factor TermPrime
9 | $ ExprPrime TermPrime | id $ | Factor -> id
| Factor | |
10 | $ ExprPrime TermPrime id | id $ | Match id
11 | $ ExprPrime TermPrime | $ | TermPrime -> epsilon
12 | $ ExprPrime | $ | ExprPrime -> epsilon
13 | $ | $ | Accept

```
Result:String accepted successfully!
```
### 5.4 Error Handling Example

Input:id + * id $

Step | Stack | Input | Action
-----|--------------------------|------------|---------------------------
1 | $ Expr | id + * id $| Expr -> Term ExprPrime
2 | $ ExprPrime Term | id + * id $| Term -> Factor TermPrime
3 | $ ExprPrime TermPrime | id + * id $| Factor -> id
| Factor | |
4 | $ ExprPrime TermPrime id | id + * id $| Match id
5 | $ ExprPrime TermPrime | + * id $ | TermPrime -> epsilon
6 | $ ExprPrime | + * id $ | ExprPrime -> + Term
| | | ExprPrime
7 | $ ExprPrime Term + | + * id $ | Match +


8 | $ ExprPrime Term | * id $ | ERROR: Unexpected ’*’
Expected: id or (
Skipping ’*’
9 | $ ExprPrime Term | id $ | Term -> Factor TermPrime
10 | $ E’ T’ F | id $ | F -> id
| ... | ... | (continues)
Result:Parsing completed with 1 error.

## 6 Deliverables

### 6.1 Required Files

Your ZIP file must contain:

22i1234-22i5678-A/
src/
For C/C++:
main.c / main.cpp
grammar.c / grammar.cpp (with .h header)
first_follow.c / first_follow.cpp (with .h header)
parser.c / parser.cpp (with .h header)
stack.c / stack.cpp (with .h header)
tree.c / tree.cpp (with .h header)
error_handler.c / error_handler.cpp (with .h)
For Java:
Main.java
Grammar.java
FirstFollow.java
Parser.java
Stack.java
Tree.java
ErrorHandler.java
input/
grammar1.txt
grammar2.txt
grammar3.txt
input_valid.txt
input_errors.txt
input_edge_cases.txt
output/
grammar_transformed.txt
first_follow_sets.txt
parsing_table.txt
parsing_trace1.txt
parsing_trace2.txt
parse_trees.txt
docs/
report.pdf
Makefile (for C/C++) or build script
README.md
Note:Include only files for the language you chose. Do not mix languages.


### 6.2 Report Requirements (report.pdf)

Include the following sections:

1. Introduction:Brief overview of LL(1) parsing
2. Approach:
     Data structures used
     Algorithm implementation details
     Design decisions
     Indirect left recursion handling approach
     Error recovery strategy chosen
3. Challenges:Difficulties faced and solutions
4. Test Cases:
     At least 3 different grammars tested
     At least 5 input strings per grammar
     Include both valid and invalid strings
     Test cases for indirect left recursion
     Test cases demonstrating error recovery
5. Verification:How you verified correctness
6. Sample Outputs:
     Screenshots of program execution
     Parse trees for accepted strings
     Error messages and recovery examples
7. Conclusion:Lessons learned

### 6.3 README.md Requirements

```
 Team members with roll numbers
 Programming language used (C, C++, or Java)
 Compilation instructions (language-specific)
 Execution instructions with examples
 Input file format specification
 Grammar file format
 Input string file format
 Sample grammar and input files explanation
 Known limitations (if any)
```
## 7 Testing Guidelines

### 7.1 Test Grammar 1 (Simple)

Start -> First Second
First -> a | epsilon
Second -> b


### 7.2 Test Grammar 2 (Expression Grammar)

Expr -> Expr + Term | Term
Term -> Term * Factor | Factor
Factor -> ( Expr ) | id

### 7.3 Test Grammar 3 (Statement Grammar)

Stmt -> if Cond then Stmt | if Cond then Stmt else Stmt | a
Cond -> b

### 7.4 Test Grammar 4 (Indirect Left Recursion)

Start -> Alpha a | b
Alpha -> Alpha c | Start d | epsilon

```
Test Requirements:
 Valid strings that should be accepted
 Invalid strings with syntax errors
 Strings with missing symbols
 Strings with extra symbols
 Empty input
 Grammar with indirect left recursion
 Grammar requiring both left factoring and left recursion removal
```
## 8 Important Requirements

```
 Choose ONE language(C, C++, or Java) for the entire assignment
 Handle indirect left recursion- not optional
 Implement error recovery- choose at least one strategy
 Generate parse trees- for all accepted strings
 Start with Part 1, complete it fully before moving to Part 2
 Test each component separately before integration
 Use modular programming - separate files for different functionalities
 For C/C++: Handle memory allocation/deallocation properly (no memory leaks - use val-
grind)
 For Java:Follow proper OOP principles and exception handling
 Test with multiple grammars (simple and complex)
 Include edge cases in testing (empty productions, epsilon, etc.)
 Document your code thoroughly
```
## 9 Common Pitfalls to Avoid

```
 Not handling epsilon productions correctly
 Incorrect FIRST/FOLLOW computation for epsilon
 Not pushing symbols in reverse order during expansion
 Forgetting to add$to FOLLOW of start symbol
```

 Not checking if grammar is LL(1) before parsing
 Poor error messages (not informative)
 For C/C++:Memory leaks, pointer errors, buffer overflows
 For Java:Not closing file streams, poor exception handling
 Not handling indirect left recursion
 Parse tree not reflecting actual derivation
 Error recovery causing infinite loops

### Good luck with your assignment!

```
Start early and test thoroughly
```

