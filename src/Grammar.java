import java.io.*;
import java.util.*;

/**
 * Grammar class: reads CFG from file, performs left factoring and left recursion removal.
 */
public class Grammar {

    // Ordered list of non-terminals (preserves order from file)
    private List<String> nonTerminals;
    // Set of terminal symbols
    private Set<String> terminals;
    // Productions: non-terminal -> list of alternatives, each alternative is a list of symbols
    private Map<String, List<List<String>>> productions;
    // Start symbol (first non-terminal in file)
    private String startSymbol;

    // Counter for generating unique prime names
    private int primeCounter = 0;

    public Grammar(String filePath) {
        nonTerminals = new ArrayList<>();
        terminals = new LinkedHashSet<>();
        productions = new LinkedHashMap<>();
        startSymbol = null;
        readFromFile(filePath);
        computeTerminals();
    }

    // ============================= GETTERS =============================

    public List<String> getNonTerminals() {
        return nonTerminals;
    }

    public Set<String> getTerminals() {
        return terminals;
    }

    public Map<String, List<List<String>>> getProductions() {
        return productions;
    }

    public String getStartSymbol() {
        return startSymbol;
    }

    public boolean isNonTerminal(String symbol) {
        return nonTerminals.contains(symbol);
    }

    public boolean isTerminal(String symbol) {
        return terminals.contains(symbol) || symbol.equals("$");
    }

    // ===================== TASK 1.1: READ CFG FROM FILE =====================

    private void readFromFile(String filePath) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("//")) continue;

                // Split on ->
                int arrowIndex = line.indexOf("->");
                if (arrowIndex == -1) {
                    System.err.println("Error: Invalid production format (missing ->): " + line);
                    continue;
                }

                String lhs = line.substring(0, arrowIndex).trim();
                String rhs = line.substring(arrowIndex + 2).trim();

                // Validate non-terminal name (must start with uppercase, multi-char preferred)
                if (lhs.isEmpty()) {
                    System.err.println("Error: Empty left-hand side in production: " + line);
                    continue;
                }

                // Register non-terminal
                if (!nonTerminals.contains(lhs)) {
                    nonTerminals.add(lhs);
                }
                if (startSymbol == null) {
                    startSymbol = lhs;
                }

                // Split RHS on | to get alternatives
                String[] alternatives = rhs.split("\\|");
                List<List<String>> altList = productions.getOrDefault(lhs, new ArrayList<>());

                for (String alt : alternatives) {
                    alt = alt.trim();
                    if (alt.isEmpty()) continue;

                    List<String> symbols = new ArrayList<>();
                    String[] tokens = alt.split("\\s+");
                    for (String token : tokens) {
                        token = token.trim();
                        if (token.equals("@")) token = "epsilon"; // @ is alternate epsilon notation
                        if (!token.isEmpty()) {
                            symbols.add(token);
                        }
                    }
                    if (!symbols.isEmpty()) {
                        altList.add(symbols);
                    }
                }

                productions.put(lhs, altList);
            }

        } catch (IOException e) {
            System.err.println("Error reading grammar file: " + e.getMessage());
            System.exit(1);
        }
    }

    /**
     * Compute terminal set = all symbols appearing in productions that are NOT non-terminals
     * and NOT epsilon.
     */
    private void computeTerminals() {
        terminals.clear();
        for (Map.Entry<String, List<List<String>>> entry : productions.entrySet()) {
            for (List<String> alt : entry.getValue()) {
                for (String symbol : alt) {
                    if (!nonTerminals.contains(symbol) && !symbol.equals("epsilon")) {
                        terminals.add(symbol);
                    }
                }
            }
        }
    }

    // ==================== TASK 1.2: LEFT FACTORING ====================

    public void leftFactor() {
        boolean changed = true;
        while (changed) {
            changed = false;
            // Iterate over a copy since we may add new non-terminals
            List<String> ntCopy = new ArrayList<>(nonTerminals);
            for (String nt : ntCopy) {
                if (leftFactorNonTerminal(nt)) {
                    changed = true;
                }
            }
        }
        computeTerminals();
    }

    /**
     * Left factor a single non-terminal.
     * Returns true if any factoring was done.
     */
    private boolean leftFactorNonTerminal(String nt) {
        List<List<String>> alts = productions.get(nt);
        if (alts == null || alts.size() < 2) return false;

        // Group alternatives by their first symbol
        Map<String, List<List<String>>> groups = new LinkedHashMap<>();
        for (List<String> alt : alts) {
            String firstSymbol = alt.get(0);
            groups.computeIfAbsent(firstSymbol, k -> new ArrayList<>()).add(alt);
        }

        // Find a group with more than one alternative (common prefix)
        for (Map.Entry<String, List<List<String>>> entry : groups.entrySet()) {
            List<List<String>> group = entry.getValue();
            if (group.size() > 1) {
                // Find longest common prefix
                List<String> prefix = longestCommonPrefix(group);

                if (prefix.isEmpty()) continue;

                // Generate new non-terminal name
                String newNT = generatePrimeName(nt);

                // Build new alternatives for original NT
                List<List<String>> newAlts = new ArrayList<>();

                // Add the factored alternative: prefix + newNT
                List<String> factoredAlt = new ArrayList<>(prefix);
                factoredAlt.add(newNT);
                newAlts.add(factoredAlt);

                // Add alternatives that don't share this prefix
                for (List<String> alt : alts) {
                    if (!group.contains(alt)) {
                        newAlts.add(alt);
                    }
                }

                // Build alternatives for new NT (suffixes after prefix)
                List<List<String>> newNTAlts = new ArrayList<>();
                for (List<String> alt : group) {
                    List<String> suffix = new ArrayList<>(alt.subList(prefix.size(), alt.size()));
                    if (suffix.isEmpty()) {
                        suffix.add("epsilon");
                    }
                    newNTAlts.add(suffix);
                }

                // Update productions
                productions.put(nt, newAlts);
                productions.put(newNT, newNTAlts);

                // Register new non-terminal
                if (!nonTerminals.contains(newNT)) {
                    int index = nonTerminals.indexOf(nt);
                    nonTerminals.add(index + 1, newNT);
                }

                return true; // restart the process
            }
        }

        return false;
    }

    /**
     * Find the longest common prefix among a list of alternatives.
     */
    private List<String> longestCommonPrefix(List<List<String>> alternatives) {
        if (alternatives.isEmpty()) return new ArrayList<>();

        List<String> prefix = new ArrayList<>();
        int minLen = Integer.MAX_VALUE;
        for (List<String> alt : alternatives) {
            minLen = Math.min(minLen, alt.size());
        }

        for (int i = 0; i < minLen; i++) {
            String symbol = alternatives.get(0).get(i);
            boolean allMatch = true;
            for (int j = 1; j < alternatives.size(); j++) {
                if (!alternatives.get(j).get(i).equals(symbol)) {
                    allMatch = false;
                    break;
                }
            }
            if (allMatch) {
                prefix.add(symbol);
            } else {
                break;
            }
        }

        return prefix;
    }

    // ============ TASK 1.3: LEFT RECURSION REMOVAL ============

    /**
     * Remove both direct and indirect left recursion using the standard algorithm.
     * Non-terminals are processed in the order they appear in the grammar file.
     */
    public void removeLeftRecursion() {
        List<String> orderedNTs = new ArrayList<>(nonTerminals);

        for (int i = 0; i < orderedNTs.size(); i++) {
            String ai = orderedNTs.get(i);

            // Step 1: Substitute indirect left recursion
            for (int j = 0; j < i; j++) {
                String aj = orderedNTs.get(j);
                substituteProductions(ai, aj);
            }

            // Step 2: Remove direct left recursion from Ai
            String newNT = removeDirectLeftRecursion(ai);
            if (newNT != null && !orderedNTs.contains(newNT)) {
                // Insert the new NT right after ai in the ordering
                int insertPos = orderedNTs.indexOf(ai) + 1;
                orderedNTs.add(insertPos, newNT);
            }
        }

        computeTerminals();
    }

    /**
     * For each production Ai -> Aj gamma, replace Aj with all of Aj's alternatives.
     * Ai -> Aj gamma becomes Ai -> delta1 gamma | delta2 gamma | ... | deltak gamma
     * where Aj -> delta1 | delta2 | ... | deltak
     */
    private void substituteProductions(String ai, String aj) {
        List<List<String>> aiAlts = productions.get(ai);
        if (aiAlts == null) return;

        List<List<String>> ajAlts = productions.get(aj);
        if (ajAlts == null) return;

        List<List<String>> newAlts = new ArrayList<>();
        boolean substituted = false;

        for (List<String> alt : aiAlts) {
            if (!alt.isEmpty() && alt.get(0).equals(aj)) {
                // This production starts with Aj - substitute
                substituted = true;
                List<String> gamma = new ArrayList<>(alt.subList(1, alt.size()));

                for (List<String> ajAlt : ajAlts) {
                    List<String> newAlt = new ArrayList<>();
                    if (ajAlt.size() == 1 && ajAlt.get(0).equals("epsilon")) {
                        // Aj -> epsilon, so Ai -> gamma
                        if (gamma.isEmpty()) {
                            newAlt.add("epsilon");
                        } else {
                            newAlt.addAll(gamma);
                        }
                    } else {
                        newAlt.addAll(ajAlt);
                        newAlt.addAll(gamma);
                    }
                    newAlts.add(newAlt);
                }
            } else {
                newAlts.add(alt);
            }
        }

        if (substituted) {
            productions.put(ai, newAlts);
        }
    }

    /**
     * Remove direct left recursion from a single non-terminal.
     * A -> A alpha1 | A alpha2 | beta1 | beta2
     * becomes:
     * A -> beta1 APrime | beta2 APrime
     * APrime -> alpha1 APrime | alpha2 APrime | epsilon
     *
     * Returns the name of the new non-terminal if one was created, null otherwise.
     */
    private String removeDirectLeftRecursion(String nt) {
        List<List<String>> alts = productions.get(nt);
        if (alts == null) return null;

        List<List<String>> recursive = new ArrayList<>();    // A -> A alpha
        List<List<String>> nonRecursive = new ArrayList<>(); // A -> beta

        for (List<String> alt : alts) {
            if (!alt.isEmpty() && alt.get(0).equals(nt)) {
                recursive.add(alt);
            } else {
                nonRecursive.add(alt);
            }
        }

        // No direct left recursion found
        if (recursive.isEmpty()) return null;

        // If there are no non-recursive alternatives, the grammar is broken
        if (nonRecursive.isEmpty()) {
            System.err.println("Error: Non-terminal " + nt
                    + " has only left-recursive productions. Grammar cannot be transformed.");
            return null;
        }

        // Create new non-terminal
        String newNT = generatePrimeName(nt);

        // Build new productions for original NT: beta APrime for each beta
        List<List<String>> newAlts = new ArrayList<>();
        for (List<String> beta : nonRecursive) {
            List<String> newAlt = new ArrayList<>();
            if (beta.size() == 1 && beta.get(0).equals("epsilon")) {
                // beta is epsilon, so just APrime
                newAlt.add(newNT);
            } else {
                newAlt.addAll(beta);
                newAlt.add(newNT);
            }
            newAlts.add(newAlt);
        }

        // Build productions for new NT: alpha APrime for each alpha, plus epsilon
        List<List<String>> newNTAlts = new ArrayList<>();
        for (List<String> recAlt : recursive) {
            // alpha = everything after the leading nt
            List<String> alpha = new ArrayList<>(recAlt.subList(1, recAlt.size()));
            alpha.add(newNT);
            newNTAlts.add(alpha);
        }
        // Add epsilon production
        List<String> epsilonAlt = new ArrayList<>();
        epsilonAlt.add("epsilon");
        newNTAlts.add(epsilonAlt);

        // Update grammar
        productions.put(nt, newAlts);
        productions.put(newNT, newNTAlts);

        // Register new non-terminal right after nt
        if (!nonTerminals.contains(newNT)) {
            int index = nonTerminals.indexOf(nt);
            nonTerminals.add(index + 1, newNT);
        }

        return newNT;
    }

    /**
     * Generate a unique prime name for a non-terminal.
     * E.g., Expr -> ExprPrime, ExprPrime -> ExprPrime2, etc.
     */
    private String generatePrimeName(String base) {
        String candidate = base + "Prime";
        while (nonTerminals.contains(candidate) || productions.containsKey(candidate)) {
            primeCounter++;
            candidate = base + "Prime" + primeCounter;
        }
        return candidate;
    }

    // ====================== DISPLAY & OUTPUT ======================

    /**
     * Display the grammar with a title header.
     */
    public void display(String title) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println(title);
        System.out.println("=".repeat(60));
        System.out.println("Non-Terminals: " + nonTerminals);
        System.out.println("Terminals: " + terminals);
        System.out.println("Start Symbol: " + startSymbol);
        System.out.println("Productions:");
        for (String nt : nonTerminals) {
            List<List<String>> alts = productions.get(nt);
            if (alts == null) continue;
            StringBuilder sb = new StringBuilder();
            sb.append("  ").append(nt).append(" -> ");
            for (int i = 0; i < alts.size(); i++) {
                if (i > 0) sb.append(" | ");
                sb.append(String.join(" ", alts.get(i)));
            }
            System.out.println(sb.toString());
        }
        System.out.println("=".repeat(60));
    }

    /**
     * Get a formatted string of the grammar (for file output).
     */
    public String toFormattedString(String title) {
        StringBuilder sb = new StringBuilder();
        sb.append(title).append("\n");
        sb.append("-".repeat(60)).append("\n");
        sb.append("Non-Terminals: ").append(nonTerminals).append("\n");
        sb.append("Terminals: ").append(terminals).append("\n");
        sb.append("Start Symbol: ").append(startSymbol).append("\n");
        sb.append("Productions:\n");
        for (String nt : nonTerminals) {
            List<List<String>> alts = productions.get(nt);
            if (alts == null) continue;
            sb.append("  ").append(nt).append(" -> ");
            for (int i = 0; i < alts.size(); i++) {
                if (i > 0) sb.append(" | ");
                sb.append(String.join(" ", alts.get(i)));
            }
            sb.append("\n");
        }
        sb.append("\n");
        return sb.toString();
    }

    /**
     * Save transformed grammar to file.
     */
    public void saveToFile(String filePath) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {
            pw.println("Transformed Grammar");
            pw.println("-".repeat(60));
            pw.println("Non-Terminals: " + nonTerminals);
            pw.println("Terminals: " + terminals);
            pw.println("Start Symbol: " + startSymbol);
            pw.println("Productions:");
            for (String nt : nonTerminals) {
                List<List<String>> alts = productions.get(nt);
                if (alts == null) continue;
                StringBuilder sb = new StringBuilder();
                sb.append("  ").append(nt).append(" -> ");
                for (int i = 0; i < alts.size(); i++) {
                    if (i > 0) sb.append(" | ");
                    sb.append(String.join(" ", alts.get(i)));
                }
                pw.println(sb.toString());
            }
        } catch (IOException e) {
            System.err.println("Error writing grammar file: " + e.getMessage());
        }
    }
}
