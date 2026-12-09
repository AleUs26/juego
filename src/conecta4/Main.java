package conecta4;

import conecta4.ui.GameWindow;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Se conserva el estilo predeterminado si el sistema no proporciona uno.
            }
            new GameWindow().setVisible(true);
        });
    }
}
