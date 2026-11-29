package nhf.quest;

public class Quest {
    private final QuestType type;
    private final double time;
    private double timeLeft;
    private final int target;
    private int current;
    private State state;
    public enum State{
        WAITING("Hátra van"),ACTIVE("Folyamatban"),COMPLETED("Teljesítve"),FAILED("Elbukva");
        private String label;
        private State(String l){label = l;}
        public String getLabel(){return label;}
    }

    public Quest(QuestType type, double time, int target){
        this.type = type;
        this.time = time;
        this.target = target;
        state = State.WAITING;
    }

    public QuestType getType(){
        return type;
    }

    public void setTimeLeft(double t){
        timeLeft =t;
    }

    public void setState(State s){
        state = s;
    }

    public void setCurrent(int c){
        current =c;
    }

    public double getTime(){
        return time;
    }

    public double getTimeLeft(){
        return timeLeft;
    }

    public boolean isCompleted(){
        return state == State.COMPLETED;
    }
    
    public boolean isFailed(){
        return state == State.FAILED;
    }

    public State getState(){
        return state;
    }

    public int getCurrent(){
        return current;
    }

    public int getTarget(){
        return target;
    }

    public void start(){
        state = State.ACTIVE;
        current = 0;
        timeLeft = time;
    }

    public void update(double dt){
        if(state == State.ACTIVE){
            timeLeft-=dt;
            if(timeLeft<=0){
                state = State.FAILED;
            }
        }
    }

    public void onEvent(QuestType t){
        if(state==State.ACTIVE && t == type){
            current++;
            if(current==target){
                state = State.COMPLETED;
            }
        }
    }
}
