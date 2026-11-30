package nhf.station;

import nhf.entity.Entity;
import java.awt.Graphics2D;
import java.awt.Color;
import nhf.item.ItemType;
import nhf.ui.Assets;
import nhf.world.Zone;

public class Machine extends Entity {
    private String type;
    private ItemType input;
    private ItemType output;
    private double workTime = 5;
    private double progress;
    private int inputCount=0;
    private int outputCount=0;
    private int maxInput;
    private int maxOutput;
    private Zone inputZone;
    private Zone outputZone;

    public Machine(double x, double y, double w, double h, ItemType i, ItemType o, int mi, int mo, Zone iz, Zone oz, String type){
        super(x,y,w,h);
        input = i;
        output = o;
        maxInput = mi;
        maxOutput = mo;
        inputZone = iz;
        outputZone = oz;
        this.type = type;
    }

    public double getProgress(){
        return progress;
    }

    public void setProgress(double prog){
        progress = prog;
    }

    public ItemType getInputType(){
        return input;
    }

    public ItemType getOutputType(){
        return output;
    }

    public double getWorkTime(){
        return workTime;
    }

    public int getInputCount(){
        return inputCount;
    }

    public void setInputCount(int count){
        inputCount = count;
    }

    public int getOutputCount(){
        return outputCount;
    }

    public void setOutputCount(int count){
        outputCount = count;
    }

    public void decreaseOutputCount(){
        outputCount--;
    }

    public int getMaxInput(){
        return maxInput;
    }

    public int getMaxOutput(){
        return maxOutput;
    }

    public Zone getInputZone(){
        return inputZone;
    }

    public Zone getOutputZone(){
        return outputZone;
    }

    public double getProgressRatio(){
        return progress/workTime;
    }

    public int acceptInput(int amount){
        if(inputCount+amount>=maxInput){
            int accepted = maxInput-inputCount;
            inputCount = maxInput;
            return accepted;
        }
        inputCount+=amount;
        return amount;
    }

    @Override 
    public void update(double dt){
        if(inputCount == 0 || outputCount == maxOutput){
            progress = 0;
        }else{
            progress += dt;
            if(progress>=workTime){
                inputCount--;
                outputCount++;
                progress -= workTime;
            }
        }

        
    }

    @Override 
    public void render(Graphics2D g){
        switch(type){
            case "Grounder":{
                if(Assets.GROUNDER == null){
                    g.setColor(Color.GRAY);
                    g.fillRect((int)x,(int)y,(int)width,(int)height);
                }else{
                    g.drawImage(Assets.GROUNDER, (int)x, (int)y,(int)width,(int)height,null);
                }
                break;
            }
            case "Furnace":{
                if(Assets.FURNACE == null){
                    g.setColor(Color.DARK_GRAY);
                    g.fillRect((int)x,(int)y,(int)width,(int)height);
                }else{
                    g.drawImage(Assets.FURNACE, (int)x, (int)y,(int)width,(int)height,null);
                }
                break;
            }
            case "Sawmill":{
                if(Assets.SAWMILL == null){
                    g.setColor(Color.ORANGE);
                    g.fillRect((int)x,(int)y,(int)width,(int)height);
                }else{
                    g.drawImage(Assets.SAWMILL, (int)x, (int)y,(int)width,(int)height,null);
                }
            }
        }
        if(getProgressRatio()!=0){
            g.setColor(Color.GRAY);
            g.fillRect((int)(x+width+5),(int)y,5,(int)height);
            g.setColor(Color.GREEN);
            g.fillRect((int)(x+width+5),(int)y,5,(int)(height*getProgressRatio()));
        }
        g.setColor(new Color(0,255,0,99));
        g.fillRect((int)inputZone.getX(),(int)inputZone.getY(),(int)inputZone.getWidth(),(int)inputZone.getHeight());
        g.fillRect((int)outputZone.getX(),(int)outputZone.getY(),(int)outputZone.getWidth(),(int)outputZone.getHeight());
    }

}
