import java.util.*;

/**
 * ErrorHandler class: detects parsing errors and implements panic-mode recovery.
 */
public class ErrorHandler {

    /**
     * Represents a single parsing error.
     */
    public static class ParseError {
        private int position;
        private String found;
        private String expected;
        private String message;
        private String recoveryAction;

        public ParseError(int position, String found, String expected, String message, String recoveryAction) {
            this.position = position;
            this.found = found;
            this.expected = expected;
            this.message = message;
            this.recoveryAction = recoveryAction;
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("Error at position ").append(position).append(": ").append(message);
            if (found != null) {
                sb.append(" (found '").append(found).append("'");
                if (expected != null) {
                    sb.append(", expected: ").append(expected);
                }
                sb.append(")");
            }
            if (recoveryAction != null) {
                sb.append(" [Recovery: ").append(recoveryAction).append("]");
            }
            return sb.toString();
        }
    }

    private List<ParseError> errors;

    public ErrorHandler() {
        this.errors = new ArrayList<>();
    }

    /**
     * Clear all recorded errors (for a new parse).
     */
    public void clear() {
        errors.clear();
    }

    /**
     * Check if any errors were recorded.
     */
    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    /**
     * Get the number of errors recorded.
     */
    public int getErrorCount() {
        return errors.size();
    }

    /**
     * Get all recorded errors.
     */
    public List<ParseError> getErrors() {
        return errors;
    }

    /**
     * Handle error: empty table entry (no production for M[nonTerminal][input]).
     * Implements panic-mode recovery by skipping input tokens until a
     * synchronizing token (from FOLLOW set) is found, then pops the non-terminal.
     *
     * @param nonTerminal The non-terminal on top of the stack
     * @param input       The current input tokens
     * @param inputPos    Current position in input
     * @param followSet   The FOLLOW set of the non-terminal
     * @param parsingTable The parsing table (to find expected terminals)
     * @param stack       The parsing stack
     * @return The new input position after recovery (-1 if unrecoverable)
     */
    public int handleEmptyEntry(String nonTerminal, String[] input, int inputPos,
                                 Set<String> followSet, Map<String, Map<String, List<String>>> parsingTable,
                                 Stack stack) {
        String foundToken = (inputPos < input.length) ? input[inputPos] : "$";

        // Determine expected tokens
        Map<String, List<String>> row = parsingTable.get(nonTerminal);
        StringBuilder expectedSb = new StringBuilder();
        if (row != null) {
            for (Map.Entry<String, List<String>> entry : row.entrySet()) {
                if (entry.getValue() != null && !entry.getValue().isEmpty()) {
                    if (expectedSb.length() > 0) expectedSb.append(", ");
                    expectedSb.append(entry.getKey());
                }
            }
        }
        String expected = expectedSb.toString();

        String message = "Unexpected token '" + foundToken + "', no production for " + nonTerminal;
        String recoveryAction;

        // Synchronizing tokens: FOLLOW(NT) ∪ {$}
        Set<String> syncTokens = new LinkedHashSet<>(followSet);
        syncTokens.add("$");

        if (syncTokens.contains(foundToken)) {
            // Current token is in FOLLOW - pop the non-terminal (treat as epsilon)
            stack.pop();
            recoveryAction = "Popped " + nonTerminal + " from stack (sync token '" + foundToken + "' in FOLLOW set)";
        } else {
            // Skip input tokens until we find either:
            //   (a) a token with an entry in M[NT][token]  → keep NT on stack and retry
            //   (b) a sync token (FOLLOW ∪ {$})            → pop NT from stack
            int skippedCount = 0;
            while (inputPos < input.length
                    && !syncTokens.contains(input[inputPos])
                    && (row == null || !row.containsKey(input[inputPos]))) {
                inputPos++;
                skippedCount++;
            }

            String stoppedAt = (inputPos < input.length) ? input[inputPos] : "$";
            if (!syncTokens.contains(stoppedAt) && row != null && row.containsKey(stoppedAt)) {
                // Found a token we can apply a production for — keep NT, let parser retry
                recoveryAction = "Skipped " + skippedCount + " token(s) to '" + stoppedAt + "'";
            } else {
                // Stopped at a sync token — pop NT
                stack.pop();
                recoveryAction = "Skipped " + skippedCount + " token(s), popped " + nonTerminal + " from stack";
            }
        }

        ParseError error = new ParseError(inputPos, foundToken, expected, message, recoveryAction);
        errors.add(error);

        return inputPos;
    }

    /**
     * Handle error: terminal mismatch (expected terminal != current input).
     * Recovery: pop the expected terminal from stack (skip it).
     *
     * @param expected The terminal expected (on top of stack)
     * @param found    The current input token
     * @param inputPos Current position in input
     * @param stack    The parsing stack
     * @return The new input position after recovery
     */
    public int handleTerminalMismatch(String expected, String found, int inputPos, Stack stack) {
        String message = "Expected '" + expected + "' but found '" + found + "'";
        String recoveryAction = "Popped '" + expected + "' from stack (missing token)";

        stack.pop();

        ParseError error = new ParseError(inputPos, found, expected, message, recoveryAction);
        errors.add(error);

        return inputPos; // Don't advance input, retry with next stack symbol
    }

    /**
     * Handle error: premature end of input.
     */
    public void handlePrematureEnd(Stack stack) {
        StringBuilder remaining = new StringBuilder();
        while (!stack.isEmpty()) {
            String s = stack.pop();
            if (remaining.length() > 0) remaining.append(", ");
            remaining.append(s);
        }
        String message = "Unexpected end of input. Remaining stack: " + remaining;
        ParseError error = new ParseError(-1, "$", remaining.toString(), message, "Parsing terminated");
        errors.add(error);
    }

    /**
     * Display all errors.
     */
    public void displayErrors() {
        if (errors.isEmpty()) {
            System.out.println("  No errors detected.");
            return;
        }
        System.out.println("\n  Errors (" + errors.size() + " found):");
        for (int i = 0; i < errors.size(); i++) {
            System.out.println("    " + (i + 1) + ". " + errors.get(i));
        }
    }

    /**
     * Get error report as string (for file output).
     */
    public String getErrorReport() {
        StringBuilder sb = new StringBuilder();
        if (errors.isEmpty()) {
            sb.append("  No errors detected.\n");
        } else {
            sb.append("  Errors (").append(errors.size()).append(" found):\n");
            for (int i = 0; i < errors.size(); i++) {
                sb.append("    ").append(i + 1).append(". ").append(errors.get(i)).append("\n");
            }
        }
        return sb.toString();
    }
}
