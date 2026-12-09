package conecta4.ui;

import conecta4.controller.GameController;
import conecta4.model.Board;
import conecta4.model.Game;
import conecta4.ranking.PlayerScore;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.SwingConstants;

/** Interfaz gráfica Swing para jugar Conecta 4. */
public class GameWindow extends JFrame {
    private static final Color NAVY = new Color(18, 29, 52);
    private static final Color PANEL = new Color(29, 45, 73);
    private static final Color BOARD_BLUE = new Color(35, 94, 165);
    private static final Color RED = new Color(244, 91, 91);
    private static final Color YELLOW = new Color(255, 207, 76);
    private static final Color WHITE = new Color(245, 247, 250);

    private final GameController controller = new GameController();
    private final ChipButton[][] cells = new ChipButton[Board.ROWS][Board.COLUMNS];
    private final JComboBox<String> modeBox = new JComboBox<>(
            new String[]{"Dos jugadores", "Contra computadora"});
    private final JTextField firstName = new JTextField("Jugador 1", 12);
    private final JTextField secondName = new JTextField("Jugador 2", 12);
    private final JLabel statusLabel = new JLabel("Conecta cuatro fichas para ganar.");
    private final JLabel movesLabel = new JLabel("Movimientos: 0");
    private final JButton undoButton = new JButton("Deshacer");

    public GameWindow() {
        setTitle("Conecta 4 - Estructuras de Datos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 660));
        setSize(1160, 820);
        setLocationRelativeTo(null);
        getContentPane().setBackground(NAVY);
        setLayout(new BorderLayout(16, 16));

        add(createHeader(), BorderLayout.NORTH);
        add(createBoardPanel(), BorderLayout.CENTER);
        add(createSidePanel(), BorderLayout.EAST);
        add(createFooter(), BorderLayout.SOUTH);

        controller.startNewGame(false, "Jugador 1", "Jugador 2");
        refreshBoard();
    }

    private JPanel createHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(NAVY);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 4, 12));

        JLabel title = new JLabel("CONECTA 4");
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        title.setForeground(WHITE);
        panel.add(title, BorderLayout.WEST);
        return panel;
    }

    private JPanel createBoardPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(NAVY);
        wrapper.setBorder(BorderFactory.createEmptyBorder(8, 22, 16, 8));

        JPanel boardPanel = new JPanel(new GridLayout(Board.ROWS, Board.COLUMNS, 8, 8));
        boardPanel.setBackground(BOARD_BLUE);
        boardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(20, 62, 116), 4),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        for (int row = 0; row < Board.ROWS; row++) {
            for (int column = 0; column < Board.COLUMNS; column++) {
                final int selectedColumn = column;
                ChipButton button = new ChipButton();
                button.setMargin(new Insets(0, 0, 0, 0));
                button.setFocusPainted(false);
                button.setBorderPainted(false);
                button.setContentAreaFilled(false);
                button.setOpaque(false);
                button.setChipColor(new Color(18, 52, 96));
                button.addActionListener(event -> play(selectedColumn));
                cells[row][column] = button;
                boardPanel.add(button);
            }
        }
        wrapper.add(boardPanel, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel createSidePanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new javax.swing.BoxLayout(panel, javax.swing.BoxLayout.Y_AXIS));
        panel.setBackground(PANEL);
        panel.setBorder(BorderFactory.createEmptyBorder(18, 16, 18, 18));
        panel.setPreferredSize(new Dimension(285, 0));

        JLabel settings = sectionTitle("PARTIDA");
        panel.add(settings);
        panel.add(gap(12));
        panel.add(fieldLabel("Modo de juego"));
        modeBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        panel.add(modeBox);
        panel.add(gap(12));
        panel.add(fieldLabel("Jugador 1 (ficha roja X)"));
        firstName.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        panel.add(firstName);
        panel.add(gap(10));
        panel.add(fieldLabel("Jugador 2 (ficha amarilla O)"));
        secondName.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        panel.add(secondName);
        panel.add(gap(14));

        JButton newGameButton = styledButton("Nueva partida", new Color(19, 126, 111));
        newGameButton.addActionListener(event -> startNewGame());
        panel.add(newGameButton);
        panel.add(gap(8));
        undoButton.setAlignmentX(LEFT_ALIGNMENT);
        undoButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        undoButton.addActionListener(event -> undo());
        panel.add(undoButton);
        panel.add(gap(8));

        JButton rankingButton = styledButton("Ver ranking", new Color(45, 91, 153));
        rankingButton.addActionListener(event -> showRanking());
        panel.add(rankingButton);
        panel.add(gap(18));

        JLabel stateTitle = sectionTitle("ESTADO");
        stateTitle.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(stateTitle);
        panel.add(gap(8));
        statusLabel.setForeground(WHITE);
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        statusLabel.setVerticalAlignment(SwingConstants.TOP);
        statusLabel.setAlignmentX(LEFT_ALIGNMENT);
        statusLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        panel.add(statusLabel);
        panel.add(gap(8));
        movesLabel.setForeground(new Color(185, 201, 222));
        movesLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        movesLabel.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(movesLabel);
        panel.add(gap(16));

        JLabel rules = sectionTitle("REGLAS");
        rules.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(rules);
        panel.add(gap(8));
        JLabel ruleText = new JLabel("<html>• Elige una columna.<br>• Las fichas caen al fondo.<br>• Gana quien alinee 4 fichas<br>  horizontal, vertical o diagonal.</html>");
        ruleText.setForeground(new Color(205, 216, 232));
        ruleText.setFont(new Font("SansSerif", Font.PLAIN, 13));
        ruleText.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(ruleText);

        return panel;
    }

    private JPanel createFooter() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(NAVY);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 24, 16, 24));
        JLabel legend = new JLabel("X  Jugador 1     O  Jugador 2 / Computadora");
        legend.setForeground(new Color(185, 201, 222));
        legend.setFont(new Font("SansSerif", Font.PLAIN, 12));
        panel.add(legend, BorderLayout.WEST);
        return panel;
    }

    private JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        label.setForeground(new Color(79, 221, 201));
        return label;
    }

    private JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(WHITE);
        label.setFont(new Font("SansSerif", Font.PLAIN, 12));
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    private JButton styledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setAlignmentX(LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
        return button;
    }

    private JPanel gap(int height) {
        JPanel gap = new JPanel();
        gap.setOpaque(false);
        gap.setMaximumSize(new Dimension(1, height));
        gap.setPreferredSize(new Dimension(1, height));
        return gap;
    }

    private void startNewGame() {
        boolean versusComputer = modeBox.getSelectedIndex() == 1;
        controller.startNewGame(versusComputer, firstName.getText(), secondName.getText());
        refreshBoard();
    }

    private void play(int column) {
        boolean played = controller.playColumn(column);
        refreshBoard();
        if (played && controller.isFinished()) {
            JOptionPane.showMessageDialog(this, controller.getLastMessage(),
                    "Fin de la partida", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void undo() {
        if (!controller.undo()) {
            JOptionPane.showMessageDialog(this,
                    "No hay jugadas disponibles para deshacer.", "Deshacer",
                    JOptionPane.INFORMATION_MESSAGE);
        }
        refreshBoard();
    }

    private void refreshBoard() {
        char[][] board = controller.getBoard();
        for (int row = 0; row < Board.ROWS; row++) {
            for (int column = 0; column < Board.COLUMNS; column++) {
                char token = board[row][column];
                ChipButton button = cells[row][column];
                if (token == Game.PLAYER_ONE) {
                    button.setChipColor(RED);
                } else if (token == Game.PLAYER_TWO) {
                    button.setChipColor(YELLOW);
                } else {
                    button.setChipColor(new Color(18, 52, 96));
                }
                boolean computerThinking = controller.isVersusComputer()
                        && controller.getCurrentPlayer() == Game.PLAYER_TWO;
                button.setEnabled(!controller.isFinished() && !controller.isColumnFull(column)
                        && !computerThinking);
            }
        }
        statusLabel.setText("<html>" + controller.getLastMessage().replace("&", "&amp;") + "</html>");
        movesLabel.setText("Movimientos: " + controller.getMoveCount());
        undoButton.setEnabled(!controller.isFinished() && controller.getMoveCount() > 0);
    }

    private void showRanking() {
        List<PlayerScore> ranking = controller.getRanking();
        if (ranking.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Todavía no hay resultados registrados.",
                    "Ranking de jugadores", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String[] columns = {"Puesto", "Jugador", "Puntos", "Victorias", "Empates", "Derrotas"};
        Object[][] rows = new Object[ranking.size()][columns.length];
        for (int i = 0; i < ranking.size(); i++) {
            PlayerScore player = ranking.get(i);
            rows[i][0] = i + 1;
            rows[i][1] = player.getName();
            rows[i][2] = player.getPoints();
            rows[i][3] = player.getWins();
            rows[i][4] = player.getDraws();
            rows[i][5] = player.getLosses();
        }

        JTable table = new JTable(rows, columns);
        table.setRowHeight(27);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.getTableHeader().setReorderingAllowed(false);
        table.setFillsViewportHeight(true);
        table.setRowSelectionAllowed(false);
        table.setCellSelectionEnabled(false);
        table.setDefaultEditor(Object.class, null);

        DefaultTableCellRenderer centered = new DefaultTableCellRenderer();
        centered.setHorizontalAlignment(SwingConstants.CENTER);
        for (int column : new int[]{0, 2, 3, 4, 5}) {
            table.getColumnModel().getColumn(column).setCellRenderer(centered);
        }
        DefaultTableCellRenderer headerCentered =
                (DefaultTableCellRenderer) table.getTableHeader().getDefaultRenderer();
        headerCentered.setHorizontalAlignment(SwingConstants.CENTER);

        table.getColumnModel().getColumn(0).setPreferredWidth(58);
        table.getColumnModel().getColumn(1).setPreferredWidth(145);
        table.getColumnModel().getColumn(2).setPreferredWidth(68);
        table.getColumnModel().getColumn(3).setPreferredWidth(86);
        table.getColumnModel().getColumn(4).setPreferredWidth(78);
        table.getColumnModel().getColumn(5).setPreferredWidth(82);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(560,
                Math.min(360, 48 + ranking.size() * 27)));
        JOptionPane.showMessageDialog(this, scrollPane, "Ranking de jugadores",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /** Botón de casilla que dibuja una ficha circular grande. */
    private static class ChipButton extends JButton {
        private Color chipColor = new Color(18, 52, 96);

        private void setChipColor(Color color) {
            chipColor = color;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            int diameter = Math.max(12, Math.min(getWidth(), getHeight()) - 12);
            int x = (getWidth() - diameter) / 2;
            int y = (getHeight() - diameter) / 2;

            g2.setColor(chipColor.darker());
            g2.fillOval(x, y + 2, diameter, diameter);
            g2.setColor(chipColor);
            g2.fillOval(x, y, diameter, diameter);
            g2.dispose();
        }
    }

}
