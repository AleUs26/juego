package pruebas;

import conecta4.ai.ConnectFourAI;
import conecta4.controller.GameController;
import conecta4.model.Board;
import conecta4.model.Game;
import conecta4.ranking.PlayerScore;
import conecta4.ranking.Scoreboard;
import java.util.List;

/** Pruebas manuales automatizadas sin librerías externas (ejecutar con -ea). */
public class PruebasConecta4 {
    public static void main(String[] args) {
        probarCaidaDeFichas();
        probarCuatroDirecciones();
        probarTurnosYDeshacer();
        probarVictoriaDePartida();
        probarDeshacerContraComputadora();
        probarComputadora();
        probarOrdenamientoDelRanking();
        System.out.println("Todas las pruebas finalizaron correctamente.");
    }

    private static void probarCaidaDeFichas() {
        Board board = new Board();
        assert board.dropToken(0, Game.PLAYER_ONE) == 5;
        assert board.dropToken(0, Game.PLAYER_TWO) == 4;
        assert board.isColumnFull(7);
        for (int i = 0; i < Board.ROWS; i++) {
            assert board.dropToken(1, i % 2 == 0 ? Game.PLAYER_ONE : Game.PLAYER_TWO) >= 0;
        }
        assert board.isColumnFull(1);
        assert board.dropToken(1, Game.PLAYER_ONE) == -1;
    }

    private static void probarCuatroDirecciones() {
        char[][] board = new char[Board.ROWS][Board.COLUMNS];
        for (int row = 0; row < Board.ROWS; row++) {
            for (int column = 0; column < Board.COLUMNS; column++) board[row][column] = Board.EMPTY;
        }
        board[5][0] = board[5][1] = board[5][2] = board[5][3] = Game.PLAYER_ONE;
        assert Board.hasWinner(board, Game.PLAYER_ONE); // horizontal

        for (int row = 0; row < Board.ROWS; row++) {
            for (int column = 0; column < Board.COLUMNS; column++) board[row][column] = Board.EMPTY;
        }
        board[2][0] = board[3][0] = board[4][0] = board[5][0] = Game.PLAYER_TWO;
        assert Board.hasWinner(board, Game.PLAYER_TWO); // vertical

        for (int row = 0; row < Board.ROWS; row++) {
            for (int column = 0; column < Board.COLUMNS; column++) board[row][column] = Board.EMPTY;
        }
        board[5][0] = board[4][1] = board[3][2] = board[2][3] = Game.PLAYER_ONE;
        assert Board.hasWinner(board, Game.PLAYER_ONE); // diagonal ascendente

        for (int row = 0; row < Board.ROWS; row++) {
            for (int column = 0; column < Board.COLUMNS; column++) board[row][column] = Board.EMPTY;
        }
        board[0][0] = board[1][1] = board[2][2] = board[3][3] = Game.PLAYER_TWO;
        assert Board.hasWinner(board, Game.PLAYER_TWO); // diagonal descendente
    }

    private static void probarTurnosYDeshacer() {
        Game game = new Game();
        assert game.getCurrentPlayer() == Game.PLAYER_ONE;
        assert game.play(0);
        assert game.getCurrentPlayer() == Game.PLAYER_TWO;
        assert game.play(1);
        assert game.getMoveCount() == 2;
        assert game.undoLastMove();
        assert game.getCurrentPlayer() == Game.PLAYER_TWO;
        assert game.getMoveCount() == 1;
        assert game.getBoardSnapshot()[5][1] == Board.EMPTY;
    }


    private static void probarVictoriaDePartida() {
        Game game = new Game();
        int[] columns = {0, 6, 1, 6, 2, 5, 3};
        for (int column : columns) assert game.play(column);
        assert game.getWinner() == Game.PLAYER_ONE;
        assert game.isFinished();
    }

    private static void probarDeshacerContraComputadora() {
        GameController controller = new GameController();
        controller.startNewGame(true, "Ana", "Computadora");
        assert controller.playColumn(0);
        assert controller.getMoveCount() == 2;
        assert controller.undo();
        assert controller.getMoveCount() == 0;
        assert controller.getCurrentPlayer() == Game.PLAYER_ONE;
    }

    private static void probarComputadora() {
        ConnectFourAI ai = new ConnectFourAI();
        Board board = new Board();
        int column = ai.chooseColumn(board.getSnapshot(), Game.PLAYER_TWO, Game.PLAYER_ONE);
        assert column >= 0 && column < Board.COLUMNS;
        assert ai.getLastSearchTree() != null;
        assert !ai.getLastSearchTree().getChildren().isEmpty();

        char[][] winningBoard = emptyBoard();
        winningBoard[5][0] = winningBoard[5][1] = winningBoard[5][2] = Game.PLAYER_TWO;
        assert ai.chooseColumn(winningBoard, Game.PLAYER_TWO, Game.PLAYER_ONE) == 3;

        char[][] blockingBoard = emptyBoard();
        blockingBoard[5][0] = blockingBoard[5][1] = blockingBoard[5][2] = Game.PLAYER_ONE;
        assert ai.chooseColumn(blockingBoard, Game.PLAYER_TWO, Game.PLAYER_ONE) == 3;
    }

    private static char[][] emptyBoard() {
        char[][] board = new char[Board.ROWS][Board.COLUMNS];
        for (int row = 0; row < Board.ROWS; row++) {
            for (int column = 0; column < Board.COLUMNS; column++) board[row][column] = Board.EMPTY;
        }
        return board;
    }

    private static void probarOrdenamientoDelRanking() {
        Scoreboard scoreboard = new Scoreboard();
        scoreboard.recordWin("Ana", "Luis");
        scoreboard.recordWin("Ana", "Pedro");
        scoreboard.recordDraw("Luis", "Pedro");
        List<PlayerScore> ranking = scoreboard.getSortedRanking();
        assert ranking.get(0).getName().equals("Ana");
        assert ranking.get(0).getPoints() == 6;
    }
}
