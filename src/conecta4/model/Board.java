package conecta4.model;

import java.util.ArrayList;
import java.util.List;

/** Tablero de Conecta 4: 6 filas por 7 columnas. */
public class Board {
    public static final int ROWS = 6;
    public static final int COLUMNS = 7;
    public static final char EMPTY = '-';

    private final char[][] cells;

    public Board() {
        cells = new char[ROWS][COLUMNS];
        clear();
    }

    public void clear() {
        for (int row = 0; row < ROWS; row++) {
            for (int column = 0; column < COLUMNS; column++) {
                cells[row][column] = EMPTY;
            }
        }
    }

    /** Coloca una ficha en la parte inferior disponible. Devuelve la fila o -1. */
    public int dropToken(int column, char token) {
        return dropToken(cells, column, token);
    }

    public char getCell(int row, int column) {
        return cells[row][column];
    }

    public char[][] getSnapshot() {
        return copy(cells);
    }

    public boolean isColumnFull(int column) {
        return column < 0 || column >= COLUMNS || cells[0][column] != EMPTY;
    }

    public boolean isFull() {
        return isFull(cells);
    }

    public boolean hasWinner(char token) {
        return hasWinner(cells, token);
    }

    public void removeToken(int row, int column) {
        if (row >= 0 && row < ROWS && column >= 0 && column < COLUMNS) {
            cells[row][column] = EMPTY;
        }
    }

    public static int dropToken(char[][] board, int column, char token) {
        if (board == null || column < 0 || column >= COLUMNS) {
            return -1;
        }
        for (int row = ROWS - 1; row >= 0; row--) {
            if (board[row][column] == EMPTY) {
                board[row][column] = token;
                return row;
            }
        }
        return -1;
    }

    public static boolean hasWinner(char[][] board, char token) {
        if (board == null) {
            return false;
        }
        int[][] directions = {{0, 1}, {1, 0}, {1, 1}, {-1, 1}};
        for (int row = 0; row < ROWS; row++) {
            for (int column = 0; column < COLUMNS; column++) {
                if (board[row][column] != token) {
                    continue;
                }
                for (int[] direction : directions) {
                    int endRow = row + 3 * direction[0];
                    int endColumn = column + 3 * direction[1];
                    if (endRow < 0 || endRow >= ROWS || endColumn < 0 || endColumn >= COLUMNS) {
                        continue;
                    }
                    boolean fourInLine = true;
                    for (int step = 1; step <= 3; step++) {
                        int nextRow = row + step * direction[0];
                        int nextColumn = column + step * direction[1];
                        if (board[nextRow][nextColumn] != token) {
                            fourInLine = false;
                            break;
                        }
                    }
                    if (fourInLine) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static boolean isFull(char[][] board) {
        if (board == null) {
            return false;
        }
        for (int column = 0; column < COLUMNS; column++) {
            if (board[0][column] == EMPTY) {
                return false;
            }
        }
        return true;
    }

    public static List<Integer> availableColumns(char[][] board) {
        List<Integer> columns = new ArrayList<>();
        if (board == null) {
            return columns;
        }
        for (int column = 0; column < COLUMNS; column++) {
            if (board[0][column] == EMPTY) {
                columns.add(column);
            }
        }
        return columns;
    }

    public static char[][] copy(char[][] original) {
        char[][] result = new char[ROWS][COLUMNS];
        if (original == null) {
            return result;
        }
        for (int row = 0; row < ROWS; row++) {
            System.arraycopy(original[row], 0, result[row], 0, COLUMNS);
        }
        return result;
    }
}
