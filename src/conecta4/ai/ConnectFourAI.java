package conecta4.ai;

import conecta4.model.Board;
import java.util.ArrayList;
import java.util.List;

/** Computadora sencilla que evalúa jugadas mediante un árbol Minimax recursivo. */
public class ConnectFourAI {
    private static final int SEARCH_DEPTH = 4;
    private static final int WIN_SCORE = 1_000_000;
    private SearchNode lastSearchTree;

    public int chooseColumn(char[][] board, char aiToken, char humanToken) {
        lastSearchTree = new SearchNode(Board.copy(board), -1);
        int bestColumn = -1;
        int bestScore = Integer.MIN_VALUE;

        for (int column : centerFirst(Board.availableColumns(board))) {
            char[][] nextBoard = Board.copy(board);
            Board.dropToken(nextBoard, column, aiToken);
            SearchNode child = new SearchNode(nextBoard, column);
            lastSearchTree.addChild(child);

            int score = minimax(child, SEARCH_DEPTH - 1, false,
                    aiToken, humanToken, Integer.MIN_VALUE, Integer.MAX_VALUE);
            if (score > bestScore) {
                bestScore = score;
                bestColumn = column;
            }
        }
        return bestColumn;
    }

    public SearchNode getLastSearchTree() {
        return lastSearchTree;
    }

    private int minimax(SearchNode node, int depth, boolean maximizing,
                        char aiToken, char humanToken, int alpha, int beta) {
        char[][] board = node.getBoard();

        if (Board.hasWinner(board, aiToken)) return WIN_SCORE + depth;
        if (Board.hasWinner(board, humanToken)) return -WIN_SCORE - depth;
        if (depth == 0 || Board.isFull(board)) return evaluateBoard(board, aiToken, humanToken);

        List<Integer> columns = centerFirst(Board.availableColumns(board));
        if (columns.isEmpty()) return evaluateBoard(board, aiToken, humanToken);

        if (maximizing) {
            int best = Integer.MIN_VALUE;
            for (int column : columns) {
                char[][] nextBoard = Board.copy(board);
                Board.dropToken(nextBoard, column, aiToken);
                SearchNode child = new SearchNode(nextBoard, column);
                node.addChild(child);
                int score = minimax(child, depth - 1, false,
                        aiToken, humanToken, alpha, beta);
                best = Math.max(best, score);
                alpha = Math.max(alpha, best);
                if (beta <= alpha) break;
            }
            return best;
        }

        int best = Integer.MAX_VALUE;
        for (int column : columns) {
            char[][] nextBoard = Board.copy(board);
            Board.dropToken(nextBoard, column, humanToken);
            SearchNode child = new SearchNode(nextBoard, column);
            node.addChild(child);
            int score = minimax(child, depth - 1, true,
                    aiToken, humanToken, alpha, beta);
            best = Math.min(best, score);
            beta = Math.min(beta, best);
            if (beta <= alpha) break;
        }
        return best;
    }

    private int evaluateBoard(char[][] board, char aiToken, char humanToken) {
        int score = 0;
        int center = Board.COLUMNS / 2;
        for (int row = 0; row < Board.ROWS; row++) {
            if (board[row][center] == aiToken) score += 4;
            if (board[row][center] == humanToken) score -= 4;
        }

        for (int row = 0; row < Board.ROWS; row++) {
            for (int column = 0; column < Board.COLUMNS; column++) {
                score += scoreWindow(board, row, column, 0, 1, aiToken, humanToken);
                score += scoreWindow(board, row, column, 1, 0, aiToken, humanToken);
                score += scoreWindow(board, row, column, 1, 1, aiToken, humanToken);
                score += scoreWindow(board, row, column, -1, 1, aiToken, humanToken);
            }
        }
        return score;
    }

    private int scoreWindow(char[][] board, int row, int column, int rowStep, int colStep,
                            char aiToken, char humanToken) {
        int endRow = row + 3 * rowStep;
        int endColumn = column + 3 * colStep;
        if (endRow < 0 || endRow >= Board.ROWS || endColumn < 0 || endColumn >= Board.COLUMNS) {
            return 0;
        }

        int ai = 0;
        int human = 0;
        int empty = 0;
        for (int step = 0; step < 4; step++) {
            char value = board[row + step * rowStep][column + step * colStep];
            if (value == aiToken) ai++;
            else if (value == humanToken) human++;
            else empty++;
        }

        if (ai == 4) return 100_000;
        if (human == 4) return -100_000;
        if (ai == 3 && empty == 1) return 100;
        if (ai == 2 && empty == 2) return 12;
        if (human == 3 && empty == 1) return -120;
        if (human == 2 && empty == 2) return -14;
        return 0;
    }

    private List<Integer> centerFirst(List<Integer> available) {
        int[] preference = {3, 2, 4, 1, 5, 0, 6};
        List<Integer> ordered = new ArrayList<>();
        for (int column : preference) {
            if (available.contains(column)) ordered.add(column);
        }
        return ordered;
    }
}
