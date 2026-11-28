package nhf.station;

import nhf.entity.Entity;
import java.awt.Graphics2D;
import java.awt.Color;
import nhf.item.ItemType;
import nhf.world.Zone;

public class Machine extends Entity {
    private Color color;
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

    public Machine(double x, double y, double w, double h, ItemType i, ItemType o, int mi, int mo, Zone iz, Zone oz, Color clr){
        super(x,y,w,h);
        input = i;
        output = o;
        maxInput = mi;
        maxOutput = mo;
        inputZone = iz;
        outputZone = oz;
        color = clr;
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
        g.setColor(color);
        g.fillRect((int)x,(int)y,(int)width,(int)height);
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
