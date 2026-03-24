import java.io.*;
import java.util.*;

/**
 * Parser class: builds LL(1) parsing table and performs stack-based predictive parsing.
 */
public class Parser {

    private Grammar grammar;
    private FirstFollow firstFollow;
    private ErrorHandler errorHandler;

    // Parsing table: M[nonTerminal][terminal] = production (list of symbols)
    private Map<String, Map<String, List<String>>> parsingTable;

    // Store the production string for display: M[nonTerminal][terminal] = "NT -> sym1 sym2 ..."
    private Map<String, Map<String, String>> parsingTableDisplay;

    // Parsing traces (accumulated across parse calls)
    private List<String> allTraces;

    // Parse trees (accumulated across parse calls)
    private List<String> allParseTrees;

    // All terminals including $ for table columns
    private List<String> tableTerminals;

    // Tracks whether any LL(1) conflict was found
    private boolean isLL1 = true;

    public Parser(Grammar grammar, FirstFollow firstFollow) {
        this.grammar = grammar;
        this.firstFollow = firstFollow;
        this.errorHandler = new ErrorHandler();
        this.parsingTable = new LinkedHashMap<>();
        this.parsingTableDisplay = new LinkedHashMap<>();
        this.allTraces = new ArrayList<>();
        this.allParseTrees = new ArrayList<>();
        this.tableTerminals = new ArrayList<>();
    }

    // =============== TASK 1.6: LL(1) PARSING TABLE CONSTRUCTION ===============

    /**
     * Build the LL(1) parsing table using FIRST and FOLLOW sets.
     */
    public void buildParsingTable() {
        // Collect all terminals and add $
        tableTerminals = new ArrayList<>(grammar.getTerminals());
        if (!tableTerminals.contains("$")) {
            tableTerminals.add("$");
        }

        // Initialize empty table
        for (String nt : grammar.getNonTerminals()) {
            parsingTable.put(nt, new LinkedHashMap<>());
            parsingTableDisplay.put(nt, new LinkedHashMap<>());
        }

        // Fill the table
        for (String nt : grammar.getNonTerminals()) {
            List<List<String>> alts = grammar.getProductions().get(nt);
            if (alts == null) continue;

            for (List<String> alt : alts) {
                // Compute FIRST of the entire alternative (RHS string)
                Set<String> firstOfAlt = firstFollow.computeFirstOfString(alt);

                String productionStr = nt + " -> " + String.join(" ", alt);

                // Rule 1: For each terminal a in FIRST(alt), add production to M[nt][a]
                for (String a : firstOfAlt) {
                    if (!a.equals("epsilon")) {
                        addToTable(nt, a, alt, productionStr);
                    }
                }

                // Rule 2: If epsilon is in FIRST(alt), for each b in FOLLOW(nt), add to M[nt][b]
                if (firstOfAlt.contains("epsilon")) {
                    Set<String> followNT = firstFollow.getFollowSets().get(nt);
                    if (followNT != null) {
                        for (String b : followNT) {
                            addToTable(nt, b, alt, productionStr);
                        }
                    }
                }
            }
        }
    }

    /**
     * Add a production to the parsing table at M[nt][terminal].
     * If a cell already has a production, report an LL(1) conflict.
     */
    private void addToTable(String nt, String terminal, List<String> production, String displayStr) {
        Map<String, List<String>> row = parsingTable.get(nt);
        Map<String, String> displayRow = parsingTableDisplay.get(nt);

        if (row.containsKey(terminal) && row.get(terminal) != null) {
            // LL(1) conflict!
            isLL1 = false;
            System.err.println("WARNING: LL(1) conflict at M[" + nt + "][" + terminal + "]:");
            System.err.println("  Existing: " + displayRow.get(terminal));
            System.err.println("  New:      " + displayStr);
            System.err.println("  Grammar is NOT LL(1)! Keeping first entry.");
        } else {
            row.put(terminal, production);
            displayRow.put(terminal, displayStr);
        }
    }

    /**
     * Check if the grammar is LL(1) and report verdict.
     */
    public void checkLL1() {
        System.out.println("\n--- LL(1) Check ---");
        if (isLL1) {
            System.out.println("Result: Grammar IS LL(1). No conflicts found.");
        } else {
            System.out.println("Result: Grammar is NOT LL(1). Conflicts detected (see warnings above).");
        }
    }

    // ======================= DISPLAY PARSING TABLE =======================

    public void displayTable() {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("LL(1) Parsing Table");
        System.out.println("=".repeat(80));

        // Calculate column widths
        int ntWidth = 15;
        int colWidth = 20;

        // Header
        System.out.printf("%-" + ntWidth + "s", "");
        for (String t : tableTerminals) {
            System.out.printf("| %-" + colWidth + "s", t);
        }
        System.out.println("|");
        System.out.println("-".repeat(ntWidth + (colWidth + 2) * tableTerminals.size() + 1));

        // Rows
        for (String nt : grammar.getNonTerminals()) {
            System.out.printf("%-" + ntWidth + "s", nt);
            Map<String, String> displayRow = parsingTableDisplay.get(nt);

            for (String t : tableTerminals) {
                String entry = displayRow.getOrDefault(t, "");
                if (entry.length() > colWidth) {
                    entry = entry.substring(0, colWidth - 2) + "..";
                }
                System.out.printf("| %-" + colWidth + "s", entry);
            }
            System.out.println("|");
        }
        System.out.println("=".repeat(80));
    }

    /**
     * Save parsing table to file.
     */
    public void saveTable(String filePath) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {
            int ntWidth = 15;
            int colWidth = 25;

            pw.println("LL(1) Parsing Table");
            pw.println("=".repeat(80));

            pw.printf("%-" + ntWidth + "s", "");
            for (String t : tableTerminals) {
                pw.printf("| %-" + colWidth + "s", t);
            }
            pw.println("|");
            pw.println("-".repeat(ntWidth + (colWidth + 2) * tableTerminals.size() + 1));

            for (String nt : grammar.getNonTerminals()) {
                pw.printf("%-" + ntWidth + "s", nt);
                Map<String, String> displayRow = parsingTableDisplay.get(nt);
                for (String t : tableTerminals) {
                    String entry = displayRow.getOrDefault(t, "");
                    pw.printf("| %-" + colWidth + "s", entry);
                }
                pw.println("|");
            }

            pw.println("=".repeat(80));
            if (isLL1) {
                pw.println("LL(1) Verdict: Grammar IS LL(1). No conflicts found.");
            } else {
                pw.println("LL(1) Verdict: Grammar is NOT LL(1). Conflicts detected.");
            }

        } catch (IOException e) {
            System.err.println("Error writing parsing table file: " + e.getMessage());
        }
    }

    // ================== TASK 2.3: STACK-BASED PARSING ==================

    /**
     * Parse an input string using the LL(1) parsing table and stack.
     * Returns the parse tree root (or null if parsing failed completely).
     */
    public Tree parse(String inputString) {
        errorHandler.clear();

        System.out.println("\n" + "=".repeat(70));
        System.out.println("Parsing: \"" + inputString + "\"");
        System.out.println("=".repeat(70));

        StringBuilder traceBuilder = new StringBuilder();
        traceBuilder.append("Parsing: \"").append(inputString).append("\"\n");
        traceBuilder.append("=".repeat(70)).append("\n");

        // Tokenize input
        String[] tokens;
        if (inputString.trim().isEmpty()) {
            tokens = new String[]{"$"};
        } else {
            String[] rawTokens = inputString.trim().split("\\s+");
            tokens = new String[rawTokens.length + 1];
            System.arraycopy(rawTokens, 0, tokens, 0, rawTokens.length);
            tokens[rawTokens.length] = "$";
        }

        // Initialize stack
        Stack stack = new Stack();
        stack.push("$");
        stack.push(grammar.getStartSymbol());

        // Initialize parse tree
        Tree root = new Tree(grammar.getStartSymbol(), false);

        // Tree stack: mirrors parsing stack but holds Tree nodes
        Stack treeStackHelper = new Stack(); // we'll use a parallel list
        List<Tree> treeNodeStack = new ArrayList<>();
        treeNodeStack.add(null); // placeholder for "$"
        treeNodeStack.add(root);

        int ip = 0; // input pointer
        int step = 1;

        // Print header
        String header = String.format("%-6s| %-30s| %-25s| %s", "Step", "Stack", "Input", "Action");
        System.out.println(header);
        System.out.println("-".repeat(100));
        traceBuilder.append(header).append("\n");
        traceBuilder.append("-".repeat(100)).append("\n");

        boolean accepted = false;
        int maxSteps = tokens.length * 100; // safety limit

        while (step <= maxSteps) {
            String x = stack.peek();
            String a = tokens[ip];

            String stackStr = stack.toString();
            String inputStr = buildInputString(tokens, ip);

            if (x == null || x.equals("$")) {
                if (a.equals("$")) {
                    // Accept
                    String actionStr = "ACCEPT";
                    String line = String.format("%-6d| %-30s| %-25s| %s", step, stackStr, inputStr, actionStr);
                    System.out.println(line);
                    traceBuilder.append(line).append("\n");
                    accepted = true;
                    break;
                } else {
                    // Extra input after parsing complete
                    String actionStr = "ERROR: Extra input after parsing complete";
                    String line = String.format("%-6d| %-30s| %-25s| %s", step, stackStr, inputStr, actionStr);
                    System.out.println(line);
                    traceBuilder.append(line).append("\n");

                    errorHandler.handlePrematureEnd(stack);
                    break;
                }
            }

            if (x.equals(a)) {
                // Match
                stack.pop();
                Tree matchedNode = treeNodeStack.remove(treeNodeStack.size() - 1);

                String actionStr = "Match " + a;
                String line = String.format("%-6d| %-30s| %-25s| %s", step, stackStr, inputStr, actionStr);
                System.out.println(line);
                traceBuilder.append(line).append("\n");

                ip++;
                step++;

            } else if (!grammar.isNonTerminal(x)) {
                // Terminal mismatch - Error
                String actionStr = "ERROR: Expected '" + x + "' but found '" + a + "'";
                String line = String.format("%-6d| %-30s| %-25s| %s", step, stackStr, inputStr, actionStr);
                System.out.println(line);
                traceBuilder.append(line).append("\n");

                treeNodeStack.remove(treeNodeStack.size() - 1);
                ip = errorHandler.handleTerminalMismatch(x, a, ip, stack);
                step++;

            } else {
                // Non-terminal: look up parsing table
                Map<String, List<String>> row = parsingTable.get(x);
                List<String> production = (row != null) ? row.get(a) : null;

                if (production == null) {
                    // Error: empty table entry
                    String actionStr = "ERROR: No entry for M[" + x + "][" + a + "]";
                    String line = String.format("%-6d| %-30s| %-25s| %s", step, stackStr, inputStr, actionStr);
                    System.out.println(line);
                    traceBuilder.append(line).append("\n");

                    Tree failedNode = treeNodeStack.remove(treeNodeStack.size() - 1);
                    Set<String> follow = firstFollow.getFollowSets().get(x);
                    ip = errorHandler.handleEmptyEntry(x, tokens, ip, follow != null ? follow : new LinkedHashSet<>(),
                            parsingTable, stack);
                    // If NT still on stack (retry case: stopped at FIRST token), restore tree node
                    if (!stack.isEmpty() && x.equals(stack.peek())) {
                        treeNodeStack.add(failedNode);
                    }
                    step++;

                } else {
                    // Valid production found
                    String productionStr = x + " -> " + String.join(" ", production);
                    String actionStr = "Apply " + productionStr;
                    String line = String.format("%-6d| %-30s| %-25s| %s", step, stackStr, inputStr, actionStr);
                    System.out.println(line);
                    traceBuilder.append(line).append("\n");

                    stack.pop();
                    Tree currentNode = treeNodeStack.remove(treeNodeStack.size() - 1);

                    if (production.size() == 1 && production.get(0).equals("epsilon")) {
                        // Epsilon production - add epsilon child, don't push anything
                        Tree epsilonChild = new Tree("epsilon", true);
                        currentNode.addChild(epsilonChild);
                    } else {
                        // Push RHS symbols in reverse order onto stack
                        // Create tree children in forward order
                        List<Tree> childNodes = new ArrayList<>();
                        for (String sym : production) {
                            boolean isTerm = !grammar.isNonTerminal(sym);
                            Tree child = new Tree(sym, isTerm);
                            currentNode.addChild(child);
                            childNodes.add(child);
                        }

                        // Push in reverse order (so first symbol is on top of stack)
                        for (int i = production.size() - 1; i >= 0; i--) {
                            stack.push(production.get(i));
                            treeNodeStack.add(childNodes.get(i));
                        }
                    }

                    step++;
                }
            }
        }

        // Result
        System.out.println("-".repeat(100));
        traceBuilder.append("-".repeat(100)).append("\n");

        if (accepted && !errorHandler.hasErrors()) {
            System.out.println("Result: ACCEPTED (no errors)");
            traceBuilder.append("Result: ACCEPTED (no errors)\n");
        } else if (accepted && errorHandler.hasErrors()) {
            System.out.println("Result: ACCEPTED with " + errorHandler.getErrorCount() + " error(s) recovered");
            traceBuilder.append("Result: ACCEPTED with ").append(errorHandler.getErrorCount()).append(" error(s) recovered\n");
        } else {
            System.out.println("Result: REJECTED");
            traceBuilder.append("Result: REJECTED\n");
        }

        // Display errors
        errorHandler.displayErrors();
        traceBuilder.append(errorHandler.getErrorReport());

        // Display parse tree
        if (root != null) {
            System.out.println("\nParse Tree:");
            String treeStr = root.toPrettyString();
            System.out.println(treeStr);
            traceBuilder.append("\nParse Tree:\n").append(treeStr);

            allParseTrees.add("Input: \"" + inputString + "\"\n" + treeStr);
        }

        allTraces.add(traceBuilder.toString());

        return root;
    }

    /**
     * Build a display string for the remaining input from position ip onward.
     */
    private String buildInputString(String[] tokens, int ip) {
        StringBuilder sb = new StringBuilder();
        for (int i = ip; i < tokens.length; i++) {
            if (i > ip) sb.append(" ");
            sb.append(tokens[i]);
        }
        return sb.toString();
    }

    // ====================== OUTPUT METHODS ======================

    /**
     * Save all parsing traces to a file.
     */
    public void saveTraces(String filePath) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {
            for (String trace : allTraces) {
                pw.println(trace);
                pw.println();
            }
        } catch (IOException e) {
            System.err.println("Error writing trace file: " + e.getMessage());
        }
    }

    /**
     * Save first N traces to one file and remaining to another.
     */
    public void saveTracesplit(String filePath1, String filePath2) {
        try {
            if (allTraces.size() > 0) {
                // Save valid/first half traces to file1
                int mid = Math.max(1, allTraces.size() / 2);
                try (PrintWriter pw = new PrintWriter(new FileWriter(filePath1))) {
                    for (int i = 0; i < mid && i < allTraces.size(); i++) {
                        pw.println(allTraces.get(i));
                        pw.println();
                    }
                }
                // Save remaining traces to file2
                try (PrintWriter pw = new PrintWriter(new FileWriter(filePath2))) {
                    for (int i = mid; i < allTraces.size(); i++) {
                        pw.println(allTraces.get(i));
                        pw.println();
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error writing trace files: " + e.getMessage());
        }
    }

    /**
     * Save all parse trees to a file.
     */
    public void saveParseTrees(String filePath) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {
            pw.println("Parse Trees");
            pw.println("=".repeat(60));
            for (String tree : allParseTrees) {
                pw.println(tree);
                pw.println("-".repeat(60));
            }
        } catch (IOException e) {
            System.err.println("Error writing parse trees file: " + e.getMessage());
        }
    }

    /** Return raw list of all parsing traces (for combining across grammars). */
    public List<String> getAllTraces() {
        return allTraces;
    }

    /** Return raw list of all parse tree strings (for combining across grammars). */
    public List<String> getAllParseTrees() {
        return allParseTrees;
    }

    /** Render the LL(1) table to a String (for combined output files). */
    public String tableToString(String header) {
        StringBuilder sb = new StringBuilder();
        int ntWidth = 15;
        int colWidth = 25;
        sb.append(header).append("\n");
        sb.append("=".repeat(80)).append("\n");
        sb.append(String.format("%-" + ntWidth + "s", ""));
        for (String t : tableTerminals) sb.append(String.format("| %-" + colWidth + "s", t));
        sb.append("|\n");
        sb.append("-".repeat(ntWidth + (colWidth + 2) * tableTerminals.size() + 1)).append("\n");
        for (String nt : grammar.getNonTerminals()) {
            sb.append(String.format("%-" + ntWidth + "s", nt));
            Map<String, String> displayRow = parsingTableDisplay.get(nt);
            for (String t : tableTerminals) {
                sb.append(String.format("| %-" + colWidth + "s", displayRow.getOrDefault(t, "")));
            }
            sb.append("|\n");
        }
        sb.append("=".repeat(80)).append("\n");
        if (isLL1) {
            sb.append("LL(1) Verdict: Grammar IS LL(1). No conflicts found.\n");
        } else {
            sb.append("LL(1) Verdict: Grammar is NOT LL(1). Conflicts detected.\n");
        }
        return sb.toString();
    }

    /** Whether this grammar is LL(1). */
    public boolean getIsLL1() { return isLL1; }
}
