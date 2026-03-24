import java.io.*;
import java.util.*;

/**
 * FirstFollow class: computes FIRST and FOLLOW sets for a given grammar.
 */
public class FirstFollow {

    private Grammar grammar;
    private Map<String, Set<String>> firstSets;
    private Map<String, Set<String>> followSets;

    public FirstFollow(Grammar grammar) {
        this.grammar = grammar;
        this.firstSets = new LinkedHashMap<>();
        this.followSets = new LinkedHashMap<>();
    }

    public Map<String, Set<String>> getFirstSets() {
        return firstSets;
    }

    public Map<String, Set<String>> getFollowSets() {
        return followSets;
    }

    // ==================== TASK 1.4: FIRST SETS ====================

    /**
     * Compute FIRST sets for all non-terminals using fixed-point iteration.
     */
    public void computeFirst() {
        // Initialize FIRST sets
        for (String nt : grammar.getNonTerminals()) {
            firstSets.put(nt, new LinkedHashSet<>());
        }
        for (String t : grammar.getTerminals()) {
            Set<String> s = new LinkedHashSet<>();
            s.add(t);
            firstSets.put(t, s);
        }

        // Fixed-point iteration
        boolean changed = true;
        while (changed) {
            changed = false;
            for (String nt : grammar.getNonTerminals()) {
                List<List<String>> alts = grammar.getProductions().get(nt);
                if (alts == null) continue;

                for (List<String> alt : alts) {
                    Set<String> firstOfAlt = computeFirstOfString(alt);
                    Set<String> current = firstSets.get(nt);
                    int sizeBefore = current.size();
                    current.addAll(firstOfAlt);
                    if (current.size() != sizeBefore) {
                        changed = true;
                    }
                }
            }
        }
    }

    /**
     * Compute FIRST of a string of symbols (Y1 Y2 ... Yn).
     * Used both internally and by Parser for table construction.
     */
    public Set<String> computeFirstOfString(List<String> symbols) {
        Set<String> result = new LinkedHashSet<>();

        if (symbols.isEmpty() || (symbols.size() == 1 && symbols.get(0).equals("epsilon"))) {
            result.add("epsilon");
            return result;
        }

        for (int i = 0; i < symbols.size(); i++) {
            String yi = symbols.get(i);

            if (yi.equals("epsilon")) {
                // epsilon symbol encountered, keep going
                if (i == symbols.size() - 1) {
                    result.add("epsilon");
                }
                continue;
            }

            Set<String> firstYi = getFirstOfSymbol(yi);

            // Add everything from FIRST(Yi) except epsilon
            for (String s : firstYi) {
                if (!s.equals("epsilon")) {
                    result.add(s);
                }
            }

            // If Yi does not derive epsilon, stop
            if (!firstYi.contains("epsilon")) {
                break;
            }

            // If we reached the last symbol and it can derive epsilon, add epsilon
            if (i == symbols.size() - 1) {
                result.add("epsilon");
            }
        }

        return result;
    }

    /**
     * Get FIRST set of a single symbol (terminal or non-terminal).
     */
    private Set<String> getFirstOfSymbol(String symbol) {
        if (symbol.equals("epsilon")) {
            Set<String> s = new LinkedHashSet<>();
            s.add("epsilon");
            return s;
        }
        if (firstSets.containsKey(symbol)) {
            return firstSets.get(symbol);
        }
        // Terminal not yet in firstSets
        if (grammar.isTerminal(symbol) || !grammar.isNonTerminal(symbol)) {
            Set<String> s = new LinkedHashSet<>();
            s.add(symbol);
            firstSets.put(symbol, s);
            return s;
        }
        return new LinkedHashSet<>();
    }

    // ==================== TASK 1.5: FOLLOW SETS ====================

    /**
     * Compute FOLLOW sets for all non-terminals using fixed-point iteration.
     * Prerequisite: FIRST sets must be computed first.
     */
    public void computeFollow() {
        // Initialize FOLLOW sets
        for (String nt : grammar.getNonTerminals()) {
            followSets.put(nt, new LinkedHashSet<>());
        }

        // Rule 1: Add $ to FOLLOW(startSymbol)
        followSets.get(grammar.getStartSymbol()).add("$");

        // Fixed-point iteration
        boolean changed = true;
        while (changed) {
            changed = false;

            for (String nt : grammar.getNonTerminals()) {
                List<List<String>> alts = grammar.getProductions().get(nt);
                if (alts == null) continue;

                for (List<String> alt : alts) {
                    for (int i = 0; i < alt.size(); i++) {
                        String symbol = alt.get(i);

                        // Only process non-terminals in the RHS
                        if (!grammar.isNonTerminal(symbol)) continue;

                        // beta = everything after this symbol
                        List<String> beta = new ArrayList<>(alt.subList(i + 1, alt.size()));

                        Set<String> followB = followSets.get(symbol);
                        int sizeBefore = followB.size();

                        if (beta.isEmpty()) {
                            // Rule 3: A -> alpha B, add FOLLOW(A) to FOLLOW(B)
                            followB.addAll(followSets.get(nt));
                        } else {
                            // Rule 2: A -> alpha B beta
                            Set<String> firstBeta = computeFirstOfString(beta);

                            // Add FIRST(beta) - {epsilon} to FOLLOW(B)
                            for (String s : firstBeta) {
                                if (!s.equals("epsilon")) {
                                    followB.add(s);
                                }
                            }

                            // Rule 3: If epsilon in FIRST(beta), add FOLLOW(A) to FOLLOW(B)
                            if (firstBeta.contains("epsilon")) {
                                followB.addAll(followSets.get(nt));
                            }
                        }

                        if (followB.size() != sizeBefore) {
                            changed = true;
                        }
                    }
                }
            }
        }
    }

    // ====================== DISPLAY & OUTPUT ======================

    public void displayFirstSets() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("FIRST Sets");
        System.out.println("=".repeat(60));
        System.out.printf("%-20s | %s%n", "Non-Terminal", "FIRST Set");
        System.out.println("-".repeat(60));
        for (String nt : grammar.getNonTerminals()) {
            Set<String> first = firstSets.get(nt);
            System.out.printf("%-20s | { %s }%n", nt, String.join(", ", first));
        }
        System.out.println("=".repeat(60));
    }

    public void displayFollowSets() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("FOLLOW Sets");
        System.out.println("=".repeat(60));
        System.out.printf("%-20s | %s%n", "Non-Terminal", "FOLLOW Set");
        System.out.println("-".repeat(60));
        for (String nt : grammar.getNonTerminals()) {
            Set<String> follow = followSets.get(nt);
            System.out.printf("%-20s | { %s }%n", nt, String.join(", ", follow));
        }
        System.out.println("=".repeat(60));
    }

    /**
     * Save FIRST and FOLLOW sets to file.
     */
    public void saveToFile(String filePath) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {
            pw.println("FIRST Sets");
            pw.println("-".repeat(60));
            pw.printf("%-20s | %s%n", "Non-Terminal", "FIRST Set");
            pw.println("-".repeat(60));
            for (String nt : grammar.getNonTerminals()) {
                Set<String> first = firstSets.get(nt);
                pw.printf("%-20s | { %s }%n", nt, String.join(", ", first));
            }
            pw.println();
            pw.println("FOLLOW Sets");
            pw.println("-".repeat(60));
            pw.printf("%-20s | %s%n", "Non-Terminal", "FOLLOW Set");
            pw.println("-".repeat(60));
            for (String nt : grammar.getNonTerminals()) {
                Set<String> follow = followSets.get(nt);
                pw.printf("%-20s | { %s }%n", nt, String.join(", ", follow));
            }
        } catch (IOException e) {
            System.err.println("Error writing FIRST/FOLLOW file: " + e.getMessage());
        }
    }

    /**
     * Return FIRST and FOLLOW sets as a formatted string (for combined output).
     */
    public String toFormattedString() {
        StringBuilder sb = new StringBuilder();
        sb.append("FIRST Sets\n").append("-".repeat(60)).append("\n");
        sb.append(String.format("%-20s | %s%n", "Non-Terminal", "FIRST Set"));
        sb.append("-".repeat(60)).append("\n");
        for (String nt : grammar.getNonTerminals()) {
            Set<String> first = firstSets.get(nt);
            sb.append(String.format("%-20s | { %s }%n", nt, String.join(", ", first)));
        }
        sb.append("\nFOLLOW Sets\n").append("-".repeat(60)).append("\n");
        sb.append(String.format("%-20s | %s%n", "Non-Terminal", "FOLLOW Set"));
        sb.append("-".repeat(60)).append("\n");
        for (String nt : grammar.getNonTerminals()) {
            Set<String> follow = followSets.get(nt);
            sb.append(String.format("%-20s | { %s }%n", nt, String.join(", ", follow)));
        }
        return sb.toString();
    }
}
