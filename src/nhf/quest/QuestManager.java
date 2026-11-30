package nhf.quest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class QuestManager {
    private List<Quest> quests;
    private int currentIdx;

    public QuestManager(){
        currentIdx=0;
        quests = new ArrayList<>();
        quests.add(new Quest(QuestType.KILL_BEARS,90,8));
        quests.add(new Quest(QuestType.SELL_MEAT, 90, 7));
        quests.add(new Quest(QuestType.CHOP_TREES, 90, 3));
        getCurrent().start();
    }

    public void next(){
        currentIdx++;
        if(currentIdx<quests.size()){
            getCurrent().start();
        }
    }

    public int getCurrentIdx(){
        return currentIdx;
    }

    public void setCurrentIdx(int i){
        currentIdx = i;
    }

    public Quest getCurrent(){
        if(currentIdx>=quests.size()){
            return null;
        }
        return quests.get(currentIdx);
    }

    public void onEvent(QuestType t){
        if(getCurrent()!=null){
            getCurrent().onEvent(t);
        }
    }

    public boolean update(double dt){
        if(getCurrent()!=null){
            getCurrent().update(dt);
            if(getCurrent().isFailed()){
                next();
            }else if(getCurrent().isCompleted()){
                currentIdx++;
                return true;
            }
        }
        return false;
    }
    
    public List<Quest> getQuests(){
        return Collections.unmodifiableList(quests);
    }
}
