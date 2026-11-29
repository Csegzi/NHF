package nhf.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.List;

import javax.swing.JPanel;

import nhf.combat.Damageable;
import nhf.core.Camera;
import nhf.core.GameWorld;
import nhf.entity.Entity;
import nhf.entity.Player;
import nhf.upgrade.UpgradeZone;
import nhf.world.Region;

public class GamePanel extends JPanel {
    private GameWorld world;

    public GamePanel(GameWorld world) {
        this.world = world;
        this.setPreferredSize(new Dimension((int)Camera.VIEW_WIDTH, (int)Camera.VIEW_HEIGHT));
        this.setBackground(new Color(173, 216, 230));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        int x = (int)Math.round(world.getCamera().getX());
        int y = (int)Math.round(world.getCamera().getY());
        g2.translate(-x,-y);
        List<Entity> entities = world.getList();
        List<Region> regions = world.getLevel().getRegions();
        for(Region region : regions){
            if(!region.isLocked()){
                g2.setColor(new Color(173, 216, 230));
                g2.fillRect((int) region.getX(), (int) region.getY(), (int) region.getWidth(), (int) region.getHeight());
            }
        }
        for(UpgradeZone zone : world.getLevel().getUpgradeZones()){
            if(!zone.isCompleted()){
                zone.render(g2);
                
            }
        }
        for (Entity entity : entities) {
            if(entity instanceof Damageable d && !d.getHealth().isDead() && d.getHealth().getRatio()!=1 && !(entity instanceof Player)){
                g2.setColor(Color.GRAY);
                g2.fillRect((int)(entity.getX()+(entity.getWidth()-Damageable.BAR_WIDTH)/2),(int)entity.getY()-15 , (int)Damageable.BAR_WIDTH, (int)Damageable.BAR_HEIGHT);
                g2.setColor(Color.GREEN);
                g2.fillRect((int)(entity.getX()+(entity.getWidth()-Damageable.BAR_WIDTH)/2),(int)entity.getY()-15, (int)(Damageable.BAR_WIDTH*d.getHealth().getRatio()), (int)Damageable.BAR_HEIGHT);
            }
            entity.render(g2);
        }
        for(Region region : regions){
            if(region.isLocked()){
                g2.setColor(new Color(124,106,108));
                g2.fillRect((int) region.getX(), (int) region.getY(), (int) region.getWidth(), (int) region.getHeight());
            }
        }
        g.setColor(Color.GRAY);
        g.fillRect((int)Camera.VIEW_WIDTH/2-100, (int)Camera.VIEW_HEIGHT-35, 200, 25);
        g.setColor(Color.RED);
        g.fillRect((int)Camera.VIEW_WIDTH/2-100,(int)Camera.VIEW_HEIGHT-35 ,(int)(200*world.getPlayer().getHealth().getRatio()), 25);
        g2.dispose();
    }

    public void setGameWorld(GameWorld gw){
        world = gw;
    }
}
