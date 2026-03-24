import java.io.*;
import java.util.*;

/**
 * Main class: orchestrates grammar transformation, FIRST/FOLLOW,
 * LL(1) table, and stack-based parsing for all 4 grammars.
 * Also generates the 6 required combined output files with standard names.
 */
public class Main {

    private static String baseDir = "";

    // Accumulators for the 6 required combined output files
    private static StringBuilder combinedTransformed = new StringBuilder();
    private static StringBuilder combinedFirstFollow = new StringBuilder();
    private static StringBuilder combinedTable       = new StringBuilder();
    private static List<String>  combinedTraces      = new ArrayList<>();
    private static List<String>  combinedTrees       = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("============================================================");
        System.out.println("      LL(1) Predictive Parser - Assignment 02");
        System.out.println("             Compiler Construction (CS4031)");
        System.out.println("============================================================");

        baseDir = findBaseDir();
        System.out.println("Base directory: " + (baseDir.isEmpty() ? "." : baseDir));
        new File(baseDir + "output").mkdirs();

        if (args.length >= 1) {
            String id = getGrammarName(args[0]);
            processGrammar(id, args[0]);
        } else {
            processGrammar("grammar1", baseDir + "input/grammar1.txt");
            processGrammar("grammar2", baseDir + "input/grammar2.txt");
            processGrammar("grammar3", baseDir + "input/grammar3.txt");
            processGrammar("grammar4", baseDir + "input/grammar4.txt");
        }

        writeCombinedOutputFiles();

        System.out.println("\n" + "=".repeat(60));
        System.out.println("All processing complete. Check the output/ directory.");
        System.out.println("=".repeat(60));
    }

    // ======================================================================
    // Full pipeline for ONE grammar file
    // ======================================================================
    private static void processGrammar(String id, String grammarFile) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("  Grammar: " + id + "  (" + grammarFile + ")");
        System.out.println("=".repeat(60));

        if (!new File(grammarFile).exists()) {
            System.out.println("  [SKIP] File not found: " + grammarFile);
            return;
        }

        // ---- Part 1: Grammar Transformation ----
        Grammar grammar = new Grammar(grammarFile);
        grammar.display("Original Grammar [" + id + "]");
        grammar.leftFactor();
        grammar.display("After Left Factoring");
        grammar.removeLeftRecursion();
        grammar.display("After Left Recursion Removal (Final)");
        grammar.saveToFile(baseDir + "output/" + id + "_transformed.txt");
        System.out.println("[Saved] output/" + id + "_transformed.txt");
        combinedTransformed.append(grammar.toFormattedString("=== " + id + " (after factoring + LRR) ==="));
        combinedTransformed.append("\n");

        // ---- Part 2: FIRST and FOLLOW Sets ----
        FirstFollow ff = new FirstFollow(grammar);
        ff.computeFirst();
        ff.computeFollow();
        ff.displayFirstSets();
        ff.displayFollowSets();
        ff.saveToFile(baseDir + "output/" + id + "_first_follow.txt");
        System.out.println("[Saved] output/" + id + "_first_follow.txt");
        combinedFirstFollow.append("=== ").append(id.toUpperCase()).append(" ===\n");
        combinedFirstFollow.append(ff.toFormattedString()).append("\n");

        // ---- Part 3: LL(1) Parsing Table ----
        Parser parser = new Parser(grammar, ff);
        parser.buildParsingTable();
        parser.checkLL1();
        parser.displayTable();
        parser.saveTable(baseDir + "output/" + id + "_parsing_table.txt");
        System.out.println("[Saved] output/" + id + "_parsing_table.txt");
        combinedTable.append(parser.tableToString("=== LL(1) Table: " + id + " ===")).append("\n");

        // ---- Part 4: Stack-Based Parsing ----
        System.out.println("\n--- Stack-Based Parsing for [" + id + "] ---");

        String validFile = pickInputFile(id + "_valid.txt",      "input_valid.txt");
        String errorFile = pickInputFile(id + "_errors.txt",     "input_errors.txt");
        String edgeFile  = pickInputFile(id + "_edge_cases.txt", "input_edge_cases.txt");
        System.out.println("  Valid  : " + validFile);
        System.out.println("  Errors : " + errorFile);
        System.out.println("  Edges  : " + edgeFile);

        System.out.println("\n>>> Parsing VALID inputs:");
        for (String s : readInputFile(validFile))  parser.parse(s);
        System.out.println("\n>>> Parsing ERROR inputs:");
        for (String s : readInputFile(errorFile))  parser.parse(s);
        System.out.println("\n>>> Parsing EDGE CASE inputs:");
        for (String s : readInputFile(edgeFile))   parser.parse(s);

        parser.saveTracesplit(
            baseDir + "output/" + id + "_trace1.txt",
            baseDir + "output/" + id + "_trace2.txt");
        System.out.println("[Saved] output/" + id + "_trace1.txt, " + id + "_trace2.txt");
        parser.saveParseTrees(baseDir + "output/" + id + "_parse_trees.txt");
        System.out.println("[Saved] output/" + id + "_parse_trees.txt");

        combinedTraces.addAll(parser.getAllTraces());
        combinedTrees.addAll(parser.getAllParseTrees());
    }

    // ======================================================================
    // Write the 6 required combined output files with exact standard names
    // ======================================================================
    private static void writeCombinedOutputFiles() {
        writeFile(baseDir + "output/grammar_transformed.txt",
                  "Grammar Transformations (All Grammars)\n" + "=".repeat(60) + "\n" + combinedTransformed);
        writeFile(baseDir + "output/first_follow_sets.txt",
                  "FIRST and FOLLOW Sets (All Grammars)\n" + "=".repeat(60) + "\n" + combinedFirstFollow);
        writeFile(baseDir + "output/parsing_table.txt",
                  "LL(1) Parsing Tables (All Grammars)\n" + "=".repeat(60) + "\n" + combinedTable);

        int mid = Math.max(1, combinedTraces.size() / 2);
        StringBuilder t1 = new StringBuilder("Parsing Traces - Part 1\n" + "=".repeat(60) + "\n");
        for (int i = 0;   i < mid && i < combinedTraces.size(); i++) t1.append(combinedTraces.get(i)).append("\n");
        writeFile(baseDir + "output/parsing_trace1.txt", t1.toString());

        StringBuilder t2 = new StringBuilder("Parsing Traces - Part 2\n" + "=".repeat(60) + "\n");
        for (int i = mid; i < combinedTraces.size(); i++) t2.append(combinedTraces.get(i)).append("\n");
        writeFile(baseDir + "output/parsing_trace2.txt", t2.toString());

        StringBuilder trees = new StringBuilder("Parse Trees (All Grammars)\n" + "=".repeat(60) + "\n");
        for (String tree : combinedTrees) {
            trees.append(tree).append("\n").append("-".repeat(60)).append("\n");
        }
        writeFile(baseDir + "output/parse_trees.txt", trees.toString());

        System.out.println("\n[Saved] Required combined output files:");
        System.out.println("  output/grammar_transformed.txt");
        System.out.println("  output/first_follow_sets.txt");
        System.out.println("  output/parsing_table.txt");
        System.out.println("  output/parsing_trace1.txt");
        System.out.println("  output/parsing_trace2.txt");
        System.out.println("  output/parse_trees.txt");
    }

    private static void writeFile(String path, String content) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
            pw.print(content);
        } catch (IOException e) {
            System.err.println("Error writing " + path + ": " + e.getMessage());
        }
    }

    // ======================================================================
    // Helpers
    // ======================================================================

    private static String findBaseDir() {
        if (new File("input").isDirectory())    return "";
        if (new File("../input").isDirectory()) return "../";
        return "";
    }

    private static String getGrammarName(String path) {
        String name = new File(path).getName();
        int dot = name.lastIndexOf('.');
        return dot >= 0 ? name.substring(0, dot) : name;
    }

    private static String pickInputFile(String specific, String generic) {
        String s = baseDir + "input/" + specific;
        if (new File(s).exists()) return s;
        return baseDir + "input/" + generic;
    }

    private static List<String> readInputFile(String filePath) {
        List<String> inputs = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) {
            System.out.println("  (not found: " + filePath + " - skipping)");
            return inputs;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty() && !line.startsWith("//")) inputs.add(line);
            }
        } catch (IOException e) {
            System.err.println("Error reading: " + e.getMessage());
        }
        return inputs;
    }
}
