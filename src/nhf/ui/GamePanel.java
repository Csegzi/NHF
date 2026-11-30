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
import nhf.quest.Quest;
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
                if(Assets.OPEN == null){
                    g2.setColor(new Color(173, 216, 230));
                    g2.fillRect((int) region.getX(), (int) region.getY(), (int) region.getWidth(), (int) region.getHeight());
                }else{
                    g2.drawImage(Assets.OPEN, (int)region.getX(), (int)region.getY(),(int)region.getWidth(),(int)region.getHeight(),null);
                }
            }
        }
        for(UpgradeZone zone : world.getLevel().getUpgradeZones()){
            if(!zone.isCompleted() && zone.getRequiredLevel()<=world.getPlayer().getLevel()){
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
                if(Assets.LOCKED == null){
                    g2.setColor(new Color(124,106,108));
                    g2.fillRect((int) region.getX(), (int) region.getY(), (int) region.getWidth(), (int) region.getHeight());
                }else{
                    g2.drawImage(Assets.LOCKED, (int)region.getX(), (int)region.getY(),(int)region.getWidth(),(int)region.getHeight(),null);
                }
            }
        }
        g.setColor(Color.GRAY);
        g.fillRect((int)HUD.HEALTH_BAR_X, (int)HUD.HEALTH_BAR_Y, (int)HUD.HEALTH_BAR_WIDTH, (int)HUD.HEALTH_BAR_HEIGHT);
        g.setColor(Color.RED);
        g.fillRect((int)HUD.HEALTH_BAR_X,(int)HUD.HEALTH_BAR_Y ,(int)(HUD.HEALTH_BAR_WIDTH*world.getPlayer().getHealth().getRatio()), (int)HUD.HEALTH_BAR_HEIGHT);

        g.setColor(new Color(255,239,222));
        g.fillRect((int)HUD.CHALLANGE_X, (int)HUD.CHALLANGE_Y, (int)HUD.CHALLANGE_WIDTH, (int)HUD.CHALLANGE_HEIGHT);
        g.setColor(Color.BLACK);
        String description = new String();
        Quest current = world.getQuestManager().getCurrent();
        if(current == null){
            description = "Minden elérhető küldetést teljesítettél!";
        }else{
            description = current.getType().getDescription()+": "+current.getCurrent()+"/"+current.getTarget();
            g.drawString(String.format("%02d:%02d", (int)Math.ceil(current.getTimeLeft())/60, (int)Math.ceil(current.getTimeLeft())%60),(int) HUD.CHALLANGE_X+10,(int) HUD.CHALLANGE_Y+g.getFontMetrics().getAscent());
        }
        g.drawString(description, (int)HUD.CHALLANGE_X+10, (int)(HUD.CHALLANGE_Y+47.5));
        g2.dispose();
    }

    public void setGameWorld(GameWorld gw){
        world = gw;
    }
}
