package nhf.core;

import javax.swing.Timer;

import nhf.input.InputHandler;

public class GameLoop {
    private Timer timer;
    private GameWorld world;
    private Runnable repainter;
    private long lastTick; // ns
    private double dtThreshold; // s
    private InputHandler input;

    public GameLoop(GameWorld world, Runnable repainter, InputHandler input) {
        timer = new Timer(16, e -> tick());
        dtThreshold = 0.05;
        this.repainter = repainter;
        this.world = world;
        this.input = input;
    }

    private void tick() {
        long time = System.nanoTime();
        double dt = (time - lastTick) / (double) 1000000000;
        if (dt > dtThreshold) {
            dt = dtThreshold;
        }
        lastTick = time;
        world.getPlayer().setDirection(input.getDirX(), input.getDirY());
        world.update(dt);
        repainter.run();
    }

    public void start() {
        lastTick = System.nanoTime();
        timer.start();
    }

    public void stop() {
        timer.stop();
    }

    public boolean isRunning() {
        return timer.isRunning();
    }

    public void setGameWorld(GameWorld gw){
        world = gw;
    }
}
