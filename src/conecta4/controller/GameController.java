package conecta4.controller;

import conecta4.ai.ConnectFourAI;
import conecta4.model.Board;
import conecta4.model.Game;
import conecta4.ranking.PlayerScore;
import conecta4.ranking.Scoreboard;
import java.util.List;

/** Coordina el modelo, la computadora y el ranking sin depender de la interfaz. */
public class GameController {
    private final Game game = new Game();
    private final ConnectFourAI computer = new ConnectFourAI();
    private final Scoreboard scoreboard = new Scoreboard();
    private boolean versusComputer;
    private String playerOneName = "Jugador 1";
    private String playerTwoName = "Jugador 2";
    private String lastMessage = "Turno de Jugador 1";

    public void startNewGame(boolean versusComputer, String firstName, String secondName) {
        this.versusComputer = versusComputer;
        playerOneName = cleanName(firstName, "Jugador 1");
        playerTwoName = versusComputer ? "Computadora" : cleanName(secondName, "Jugador 2");
        game.restart();
        lastMessage = "Nueva partida. Empieza " + playerOneName + " (X).";
    }

    public boolean playColumn(int column) {
        if (game.isFinished()) {
            lastMessage = "La partida terminó. Inicia una nueva partida.";
            return false;
        }
        if (versusComputer && game.getCurrentPlayer() != Game.PLAYER_ONE) {
            return false;
        }
        if (!game.play(column)) {
            lastMessage = "Movimiento no válido: elige una columna disponible.";
            return false;
        }

        if (!game.isFinished() && versusComputer && game.getCurrentPlayer() == Game.PLAYER_TWO) {
            lastMessage = "La computadora está pensando...";
            int computerColumn = computer.chooseColumn(
                    game.getBoardSnapshot(), Game.PLAYER_TWO, Game.PLAYER_ONE);
            if (computerColumn >= 0) game.play(computerColumn);
        }

        updateMessageAndRanking();
        return true;
    }

    public boolean undo() {
        if (game.isFinished() || game.getMoveCount() == 0) return false;
        boolean undone = game.undoLastMove();
        if (versusComputer) {
            while (game.getMoveCount() > 0 && game.getCurrentPlayer() != Game.PLAYER_ONE) {
                game.undoLastMove();
            }
        }
        lastMessage = "Última jugada deshecha. Turno de " + getCurrentPlayerName() + ".";
        return undone;
    }

    private void updateMessageAndRanking() {
        if (game.getWinner() == Game.PLAYER_ONE) {
            scoreboard.recordWin(playerOneName, playerTwoName);
            lastMessage = "¡" + playerOneName + " ganó la partida!";
        } else if (game.getWinner() == Game.PLAYER_TWO) {
            scoreboard.recordWin(playerTwoName, playerOneName);
            lastMessage = "¡" + playerTwoName + " ganó la partida!";
        } else if (game.isDraw()) {
            scoreboard.recordDraw(playerOneName, playerTwoName);
            lastMessage = "Empate. El tablero está lleno.";
        } else {
            lastMessage = "Turno de " + getCurrentPlayerName() + " (" + game.getCurrentPlayer() + ").";
        }
    }

    private String cleanName(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) return fallback;
        return value.trim();
    }

    public char[][] getBoard() { return game.getBoardSnapshot(); }
    public char getCurrentPlayer() { return game.getCurrentPlayer(); }
    public char getWinner() { return game.getWinner(); }
    public boolean isDraw() { return game.isDraw(); }
    public boolean isFinished() { return game.isFinished(); }
    public boolean isColumnFull(int column) { return game.isColumnFull(column); }
    public int getMoveCount() { return game.getMoveCount(); }
    public boolean isVersusComputer() { return versusComputer; }
    public String getLastMessage() { return lastMessage; }
    public String getCurrentPlayerName() {
        return game.getCurrentPlayer() == Game.PLAYER_ONE ? playerOneName : playerTwoName;
    }
    public String getPlayerOneName() { return playerOneName; }
    public String getPlayerTwoName() { return playerTwoName; }
    public List<PlayerScore> getRanking() { return scoreboard.getSortedRanking(); }
}
