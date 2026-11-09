package nhf.core;

import java.util.ArrayList;
import java.util.List;

import nhf.entity.Player;
import nhf.entity.Entity;

public class GameWorld {
    private Player player;
    private List<Entity> entities;
    public GameWorld(){
        player = new Player(455,270,50,100);
        entities = new ArrayList<>();
        entities.add(player);
    }
    public Player getPlayer(){return player;}
    public List<Entity> getList(){return entities;}

    public void update(double dt){
        for(Entity entity : entities){
            entity.update(dt);
        }
    }
}
