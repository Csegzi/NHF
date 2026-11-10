package nhf;

import javax.swing.SwingUtilities;

import nhf.ui.GameFrame;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameFrame().setVisible(true));
    }
}
