package nhf.ui;

import nhf.core.Camera;

public class HUD {
    public static final double HEALTH_BAR_WIDTH = 200;
    public static final double HEALTH_BAR_HEIGHT= 25;
    public static final double HEALTH_BAR_X = Camera.VIEW_WIDTH/2-HEALTH_BAR_WIDTH/2;
    public static final double HEALTH_BAR_Y = Camera.VIEW_HEIGHT-HEALTH_BAR_HEIGHT-10;

    public static final double CHALLANGE_WIDTH = 150;
    public static final double CHALLANGE_HEIGHT = 75;
    public static final double CHALLANGE_X = Camera.VIEW_WIDTH - CHALLANGE_WIDTH -10;
    public static final double CHALLANGE_Y = 10;
}
