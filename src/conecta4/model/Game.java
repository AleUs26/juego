package conecta4.model;

import java.util.LinkedList;
import java.util.Queue;
import java.util.Stack;

/** Controla las reglas básicas, el turno de los jugadores y el resultado. */
public class Game {
    public static final char PLAYER_ONE = 'X';
    public static final char PLAYER_TWO = 'O';

    private final Board board;
    private final Stack<Move> history;
    private final Queue<Character> turns;
    private char winner;
    private boolean draw;

    public Game() {
        board = new Board();
        history = new Stack<>();
        turns = new LinkedList<>();
        restart();
    }

    public void restart() {
        board.clear();
        history.clear();
        turns.clear();
        turns.offer(PLAYER_ONE);
        turns.offer(PLAYER_TWO);
        winner = Board.EMPTY;
        draw = false;
    }

    /** Realiza una jugada válida. Devuelve false si la columna no se puede usar. */
    public boolean play(int column) {
        if (isFinished() || column < 0 || column >= Board.COLUMNS) {
            return false;
        }

        char player = turns.peek();
        int row = board.dropToken(column, player);
        if (row == -1) {
            return false;
        }

        history.push(new Move(row, column, player));

        if (board.hasWinner(player)) {
            winner = player;
        } else if (board.isFull()) {
            draw = true;
        } else {
            turns.poll();
            turns.offer(player);
        }
        return true;
    }

    /** Deshace la última jugada y restaura el turno de quien la realizó. */
    public boolean undoLastMove() {
        if (history.empty()) {
            return false;
        }
        Move move = history.pop();
        board.removeToken(move.getRow(), move.getColumn());
        winner = Board.EMPTY;
        draw = false;

        int attempts = 0;
        while (!turns.isEmpty() && turns.peek() != move.getPlayer() && attempts < 2) {
            turns.offer(turns.poll());
            attempts++;
        }
        return true;
    }

    public boolean isFinished() {
        return winner != Board.EMPTY || draw;
    }

    public boolean isDraw() { return draw; }
    public char getWinner() { return winner; }
    public char getCurrentPlayer() { return turns.isEmpty() ? PLAYER_ONE : turns.peek(); }
    public int getMoveCount() { return history.size(); }
    public boolean isColumnFull(int column) { return board.isColumnFull(column); }
    public char[][] getBoardSnapshot() { return board.getSnapshot(); }
}
