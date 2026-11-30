package nhf.ui;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;

import nhf.core.GameLoop;
import nhf.core.GameWorld;
import nhf.input.InputHandler;
import nhf.quest.Quest;
import nhf.save.SaveData;
import nhf.save.SaveManager;

public class GameFrame extends JFrame {
    private File saveDir;
    private JMenu loadMenu;
    private JMenuItem pauseItem;
    private boolean pause;
    private GameWorld world;
    private GamePanel panel;
    private GameLoop loop;
    private InputHandler input;

    public GameFrame() {
        super("NHF_Csegzi");
        Assets.load();
        saveDir = new File("saves");
        world = new GameWorld(new Random().nextLong());
        panel = new GamePanel(world);
        input = new InputHandler();
        input.install(panel);
        loop = new GameLoop(world, panel::repaint, input);
        this.setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter(){
            @Override 
            public void windowClosing(WindowEvent e){
                exitGame();
            }
        });

        this.setJMenuBar(createMenuBar());
        this.add(panel);
        this.pack();
        this.setLocationRelativeTo(null);
        this.setResizable(false);
        loop.start();
    }

    private JMenuBar createMenuBar() {
        JMenuBar bar = new JMenuBar();
        JMenu game = new JMenu("Játék");
        loadMenu = new JMenu("Betöltés");
        JMenuItem newgame = new JMenuItem("Új játék");
        newgame.addActionListener(e->newGame());
        JMenuItem save = new JMenuItem("Mentés");
        save.addActionListener(e->saveGame());
        pauseItem = new JMenuItem("Szünet");
        pauseItem.addActionListener(e->togglePause());
        JMenuItem challanges = new JMenuItem("Küldetések");
        challanges.addActionListener(e->showQuests());
        JMenuItem exit = new JMenuItem("Kilépés");
        exit.addActionListener(e->exitGame());

        game.add(newgame);
        game.add(save);
        game.add(loadMenu);
        game.add(pauseItem);
        game.add(challanges);
        game.add(exit);
        bar.add(game);
        rebuildLoadMenu();
        return bar;
    }

    private void newGame(){
        suspend();
        int option = JOptionPane.showConfirmDialog(null, "Új játék generálása az eddigi játékok elvesztését okozza, folytatod?");
        resume();
        if(option == JOptionPane.YES_OPTION){
            world = new GameWorld(new Random().nextLong());
            panel.setGameWorld(world);
            loop.setGameWorld(world);
        }
    }

    private boolean saveGame(){
        if(!saveDir.exists()){
            saveDir.mkdirs();
        }
        File file= new File(saveDir,System.currentTimeMillis()+".json");
        try{
            suspend();
            SaveManager.save(world.toSaveData(), file);
            resume();
        }catch(IOException e){
            suspend();
            JOptionPane.showMessageDialog(null, e.getMessage());
            resume();
            return false;
        }
        suspend();
        JOptionPane.showMessageDialog(null, "Mentve");
        resume();
        rebuildLoadMenu();
        return true;

    }

    private void rebuildLoadMenu(){
        List<File> jsons = listFiles();
        for(File f : jsons){
            String datum = new SimpleDateFormat("yyyy.MM.dd. HH:mm:ss").format(new Date(f.lastModified()));
            JMenuItem item = new JMenuItem(datum);
            item.addActionListener(e->loadGame(f));
            loadMenu.add(item);
        }
    }

    private void loadGame(File f){
        suspend();
        int option = JOptionPane.showConfirmDialog(null, "Az aktuális játék elveszik folytatod?");
        resume();
        if(option != JOptionPane.YES_OPTION){
            return;
        }
        GameWorld w;
        try{
            SaveData d = SaveManager.load(f);
            w = GameWorld.fromSaveData(d);
        }catch(IOException e){
            suspend();
            JOptionPane.showMessageDialog(null,e.getMessage());
            resume();
            return;
        }catch(RuntimeException r){
            suspend();
            JOptionPane.showMessageDialog(null, r.getMessage());
            resume();
            return;
        }
        world = w;
        panel.setGameWorld(w);
        loop.setGameWorld(w);
    }

    private List<File> listFiles(){
        loadMenu.removeAll();
        File[] files = saveDir.listFiles();
        List<File> jsons = new ArrayList<>();
        if(files == null){
            loadMenu.setEnabled(false);
            return jsons;
        }
        loadMenu.setEnabled(true);
        for(File f : files){
            if(f.getName().endsWith(".json")){
                jsons.add(f);
            }
        }
        jsons.sort(Comparator.comparingLong(File::lastModified).reversed());
        return jsons;
    }

    private void togglePause(){
        if(!pause){
            loop.stop();
            pause = true;
            pauseItem.setText("Folytatás");
        }else{
            loop.start();
            pause = false;
            pauseItem.setText("Szünet");
        }
    }

    private void suspend(){
        loop.stop();
    }

    private void resume(){
        if(!pause){
            loop.start();
        }
    }

    private void exitGame(){
        suspend();
        int option = JOptionPane.showConfirmDialog(null,"Mented a játékot kilépés előtt?");
        resume();
        switch(option){
            case JOptionPane.YES_OPTION:{
                if(saveGame()){
                    System.exit(0);
                }
                break;
            }
            case JOptionPane.NO_OPTION:{
                System.exit(0);
                break;
            }
            default:{}    
        }
    }

    private void showQuests(){
        List<Quest> list = world.getQuestManager().getQuests();
        Object[][] data = new Object[list.size()][4];
        for(int i = 0;i<list.size();i++){
            Quest q = list.get(i);
            data[i][0]=q.getType().getDescription();
            data[i][1]=q.getCurrent()+"/"+q.getTarget();
            data[i][2]=(int)q.getTime()+" mp";
            data[i][3]=q.getState().getLabel();
        }
        String columns[] = {"Küldetés","Haladás","Idő","Állapot"};
        JTable table = new JTable(data,columns);
        table.setEnabled(false);
        JScrollPane scrollpane = new JScrollPane(table);
        JDialog window = new JDialog(this, "Küldetések",true);
        window.add(scrollpane);
        window.pack();
        window.setLocationRelativeTo(this);
        suspend();
        window.setVisible(true);
        resume();
    }

}
