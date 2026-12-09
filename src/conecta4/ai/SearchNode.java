package conecta4.ai;

import java.util.ArrayList;
import java.util.List;

/** Nodo de un árbol de búsqueda: guarda un estado del tablero y sus posibles hijos. */
public class SearchNode {
    private final char[][] board;
    private final int column;
    private final List<SearchNode> children;

    public SearchNode(char[][] board, int column) {
        this.board = board;
        this.column = column;
        this.children = new ArrayList<>();
    }

    public char[][] getBoard() { return board; }
    public int getColumn() { return column; }
    public List<SearchNode> getChildren() { return children; }
    public void addChild(SearchNode child) { children.add(child); }
}
