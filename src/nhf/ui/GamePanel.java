package nhf.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.List;

import javax.swing.JPanel;

import nhf.core.GameWorld;
import nhf.entity.Entity;

public class GamePanel extends JPanel {
    private GameWorld world;

    public GamePanel(GameWorld world) {
        this.world = world;
        this.setPreferredSize(new Dimension(960, 640));
        this.setBackground(new Color(173, 216, 230));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        List<Entity> entities = world.getList();
        Graphics2D g2 = (Graphics2D) g;
        for (Entity entity : entities) {
            entity.render(g2);
        }
    }
}
