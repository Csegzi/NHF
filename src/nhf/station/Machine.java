package nhf.station;

import nhf.entity.Entity;
import java.awt.Graphics2D;
import nhf.item.ItemType;
import nhf.world.Zone;

public class Machine extends Entity {
    ItemType input;
    ItemType output;
    double workTime;
    double progress;
    int inputCount=0;
    int outputCount=0;
    int maxInput;
    int maxOutput;
    Zone inputZone;
    Zone outputZone;

    public Machine(double x, double y, double w, double h, ItemType i, ItemType o, int mi, int mo, Zone iz, Zone oz){
        super(x,y,w,h);
        input = i;
        output = o;
        maxInput = mi;
        maxOutput = mo;
        inputZone = iz;
        outputZone = oz;
    }

    public double getProgress(){
        return progress;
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

    public int getOutputCount(){
        return outputCount;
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

    public double getProgressRation(){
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

    public int giveOutput(int amount){
        if(outputCount+amount>=maxOutput){
            int given = maxOutput-outputCount;
            outputCount = maxOutput;
            return given;
        }
        outputCount += amount;
        return amount;
    }


    @Override 
    public void update(double dt){
        if(inputCount == 0 || outputCount == maxOutput){
            progress = 0;
        }else{
            progress += dt;
        }

        if(progress>=workTime){
            inputCount--;
            outputCount++;
            progress -= workTime;
        }
    }

    @Override 
    public void render(Graphics2D g){
        //empty
    }



}
