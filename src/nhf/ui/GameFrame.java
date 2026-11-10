package nhf.ui;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;

import nhf.core.GameLoop;
import nhf.core.GameWorld;
import nhf.input.InputHandler;

public class GameFrame extends JFrame {
    private GameWorld world;
    private GamePanel panel;
    private GameLoop loop;
    private InputHandler input;

    public GameFrame() {
        super("NHF_Csegzi");
        world = new GameWorld();
        panel = new GamePanel(world);
        input = new InputHandler();
        input.install(panel);
        loop = new GameLoop(world, panel::repaint, input);
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);
        this.setJMenuBar(createMenuBar());
        this.add(panel);
        this.pack();
        this.setLocationRelativeTo(null);
        this.setResizable(false);
        loop.start();
    }

    private JMenuBar createMenuBar() {
        JMenuBar bar = new JMenuBar();
        JMenu game = new JMenu("Játék");
        game.add(new JMenuItem("Új játék"));
        game.add(new JMenuItem("Mentés"));
        game.add(new JMenuItem("Betöltés"));
        game.add(new JMenuItem("Szünet"));
        game.add(new JMenuItem("Küldetések"));
        game.add(new JMenuItem("Kilépés"));
        bar.add(game);
        return bar;
    }

}
