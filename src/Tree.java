import java.util.*;

/**
 * Tree class: represents a parse tree node and provides tree display functionality.
 */
public class Tree {

    private String symbol;
    private List<Tree> children;
    private boolean isTerminal;

    public Tree(String symbol, boolean isTerminal) {
        this.symbol = symbol;
        this.isTerminal = isTerminal;
        this.children = new ArrayList<>();
    }

    public String getSymbol() {
        return symbol;
    }

    public List<Tree> getChildren() {
        return children;
    }

    public boolean isTerminal() {
        return isTerminal;
    }

    /**
     * Add a child node to this tree node.
     */
    public void addChild(Tree child) {
        children.add(child);
    }

    /**
     * Print the parse tree using an indented ASCII art format.
     */
    public String toPrettyString() {
        StringBuilder sb = new StringBuilder();
        buildPrettyString(sb, "", true, true);
        return sb.toString();
    }

    /**
     * Recursive helper for pretty printing the tree.
     */
    private void buildPrettyString(StringBuilder sb, String indent, boolean isLast, boolean isRoot) {
        if (isRoot) {
            sb.append(symbol).append("\n");
        } else {
            sb.append(indent);
            sb.append(isLast ? "└── " : "├── ");
            // Show epsilon terminals with (epsilon) for clarity
            String label = (isTerminal && symbol.equals("epsilon")) ? "(epsilon)" : symbol;
            sb.append(label).append("\n");
        }

        String childIndent = isRoot ? "" : indent + (isLast ? "    " : "│   ");

        for (int i = 0; i < children.size(); i++) {
            children.get(i).buildPrettyString(sb, childIndent, i == children.size() - 1, false);
        }
    }

    /**
     * Print tree in a simple indented format (alternative display).
     */
    public String toIndentedString() {
        StringBuilder sb = new StringBuilder();
        buildIndentedString(sb, 0);
        return sb.toString();
    }

    private void buildIndentedString(StringBuilder sb, int depth) {
        for (int i = 0; i < depth; i++) {
            sb.append("  ");
        }
        sb.append(symbol).append("\n");
        for (Tree child : children) {
            child.buildIndentedString(sb, depth + 1);
        }
    }

    @Override
    public String toString() {
        return toPrettyString();
    }
}
