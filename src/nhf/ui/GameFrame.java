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

/**
 * A játék főablaka, amely összefogja a világot, a játékciklust, a bemenetkezelést és a menüt.
 *
 * <p>A {@code Játék} menüből indítható új játék, menthető és betölthető az állás,
 * szüneteltethető a játék, megnézhetők a küldetések, és innen lehet kilépni. A
 * mentések külön, időbélyeggel elnevezett JSON fájlokba kerülnek a
 * {@code saves/} mappába, így több mentés is megmarad egymás mellett. Ezek a
 * {@code Betöltés} almenüből választhatók ki, a legutóbb módosítottal kezdve.
 *
 * <p>Minden párbeszédablak megnyitása előtt a játékciklus leáll, bezárása után
 * pedig újraindul (kivéve, ha a játékos szünetet kért), így a játék nem fut
 * tovább, amíg a játékos egy modális ablakra válaszol.
 */
public class GameFrame extends JFrame {
    /** A mentéseket tartalmazó mappa, a munkakönyvtárhoz viszonyított {@code saves} könyvtár; az első mentéskor jön létre, ha még nem létezik. */
    private File saveDir;
    /** A {@code Betöltés} almenü, amely minden mentési fájlhoz egy menüpontot tartalmaz; tartalmát a {@link #rebuildLoadMenu()} építi újra. */
    private JMenu loadMenu;
    /** A szüneteltetés menüpontja, amelynek felirata az állapottól függően {@code Szünet} vagy {@code Folytatás}. */
    private JMenuItem pauseItem;
    /**
     * Igaz, ha a játékos a menüből szüneteltette a játékot.
     *
     * <p>A {@link #resume()} ezt ellenőrzi, hogy egy párbeszédablak bezárása ne
     * indítsa újra a szüneteltetett játékot.
     */
    private boolean pause;
    /** Az aktuálisan futó játékvilág, amely új játék és betöltés esetén lecserélődik. */
    private GameWorld world;
    /** A játékvilágot kirajzoló panel. */
    private GamePanel panel;
    /** A világot ütemesen frissítő és a panelt újrarajzoltató játékciklus. */
    private GameLoop loop;
    /** A billentyűzetes bemenetet kezelő objektum, amely a panelre van telepítve. */
    private InputHandler input;

    /**
     * Létrehozza és beállítja a főablakot, majd elindítja a játékciklust.
     *
     * <p>Betölti a képeket ({@link Assets#load()}), véletlenszerű kezdőértékkel
     * (seed) új világot generál, összeköti a panelt, a bemenetkezelőt és a
     * játékciklust, majd felépíti a menüt. Az ablak bezáró gombja nem lép ki azonnal
     * ({@code DO_NOTHING_ON_CLOSE}), hanem az {@link #exitGame()} megkérdezi, hogy
     * mentsen-e a játékos. Az ablak mérete a panel ajánlott méretéhez igazodik, és
     * nem méretezhető át.
     */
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

    /**
     * Felépíti a {@code Játék} menüt tartalmazó menüsort.
     *
     * <p>Minden menüpont eseménykezelője a megfelelő privát metódust hívja, a
     * {@code Betöltés} almenüt pedig a {@link #rebuildLoadMenu()} tölti fel a már
     * meglévő mentésekkel. Mellékhatásként beállítja a {@link #loadMenu} és a
     * {@link #pauseItem} mezőt.
     *
     * @return a kész menüsor
     */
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

    /**
     * Megerősítés után új, véletlenszerűen generált világgal indítja újra a játékot.
     *
     * <p>Az aktuális világ mentetlen állapota elvész, a már elmentett fájlok
     * megmaradnak. Az új világot a panel és a játékciklus is megkapja, így a ciklust
     * nem kell újra létrehozni.
     */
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

    /**
     * Elmenti az aktuális játékállást egy új fájlba a {@code saves} mappában.
     *
     * <p>A fájl neve a mentés pillanatának időbélyege ezredmásodpercben,
     * {@code .json} kiterjesztéssel, így minden mentés új fájlba kerül, és a korábbiak
     * nem íródnak felül. A mappát szükség esetén létrehozza. Az adatokat a
     * {@link GameWorld#toSaveData()} gyűjti össze, a fájlba a
     * {@link SaveManager#save(SaveData, File)} írja; közben a játékciklus áll.
     * Sikeres mentés után visszajelzést ad, és frissíti a {@code Betöltés}
     * almenüt, hiba esetén a kivétel üzenetét jeleníti meg.
     *
     * @return {@code true}, ha a mentés sikerült, {@code false}, ha írási hiba történt
     */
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

    /**
     * Újraépíti a {@code Betöltés} almenüt a mentési mappa tartalma alapján.
     *
     * <p>Minden JSON mentéshez egy menüpontot ad, amelynek felirata a fájl utolsó
     * módosításának ideje {@code yyyy.MM.dd. HH:mm:ss} formában, kiválasztása pedig
     * az adott fájlt tölti be. A régi menüpontokat a {@link #listFiles()} törli.
     */
    private void rebuildLoadMenu(){
        List<File> jsons = listFiles();
        for(File f : jsons){
            String datum = new SimpleDateFormat("yyyy.MM.dd. HH:mm:ss").format(new Date(f.lastModified()));
            JMenuItem item = new JMenuItem(datum);
            item.addActionListener(e->loadGame(f));
            loadMenu.add(item);
        }
    }

    /**
     * Megerősítés után betölt egy mentést, és lecseréli vele az aktuális világot.
     *
     * <p>A fájlt a {@link SaveManager#load(File)} olvassa be, a világot a
     * {@link GameWorld#fromSaveData(SaveData)} építi fel újra a mentett seedből és
     * állapotlistákból. Az olvasási hibán ({@link IOException}) kívül a
     * {@link RuntimeException} kivételeket is elkapja, mert egy hiányos vagy a
     * pályához nem illő mentés a világ felépítésekor futásidejű hibát okozhat.
     * Hiba esetén megjelenik az üzenet, és az aktuális játék változatlanul
     * folytatódik.
     *
     * @param f a betöltendő mentési fájl
     */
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

    /**
     * Összegyűjti a mentési mappában található JSON fájlokat, a legújabbal kezdve.
     *
     * <p>Mellékhatásként kiüríti a {@code Betöltés} almenüt, hogy a
     * {@link #rebuildLoadMenu()} elölről tölthesse fel. Ha a mappa nem létezik vagy
     * nem olvasható, az almenüt letiltja, és üres listát ad vissza, egyébként
     * engedélyezi.
     *
     * @return a {@code .json} végű fájlok listája, utolsó módosítási idő szerint csökkenő sorrendben
     */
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

    /**
     * Szünetelteti vagy folytatja a játékot, és ennek megfelelően átírja a menüpont feliratát.
     *
     * <p>Az állapotot a {@link #pause} mező tárolja, ezt veszi figyelembe a
     * {@link #resume()} is.
     */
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

    /**
     * Ideiglenesen leállítja a játékciklust, például egy párbeszédablak idejére.
     *
     * <p>A {@link #pause} mezőt nem módosítja, így a {@link #resume()} tudja, hogy
     * újra kell-e indítani a ciklust.
     */
    private void suspend(){
        loop.stop();
    }

    /**
     * Újraindítja a játékciklust egy ideiglenes leállítás után, ha a játékos nem szüneteltette a játékot.
     *
     * <p>Szüneteltetett állapotban nem csinál semmit, így egy párbeszédablak
     * bezárása nem indítja el a megállított játékot.
     */
    private void resume(){
        if(!pause){
            loop.start();
        }
    }

    /**
     * Kilépés előtt megkérdezi, hogy mentsen-e a játékos, és a válasz szerint jár el.
     *
     * <p>Igen válasz esetén ment, és csak sikeres mentés után lép ki, hogy hiba
     * esetén ne vesszen el az állás. Nem válasz esetén mentés nélkül kilép. Mégse
     * vagy a párbeszédablak bezárása esetén a játék folytatódik. Az ablak bezáró
     * gombja és a {@code Kilépés} menüpont is ezt hívja.
     */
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

    /**
     * Modális ablakban, táblázatban megjeleníti az összes küldetést.
     *
     * <p>A {@link JTable} soronként egy küldetést mutat négy oszlopban: a leírást,
     * a haladást {@code aktuális/cél} alakban, a teljesítésre adott teljes időt
     * másodpercben és az állapotot. A táblázat nem szerkeszthető. Amíg az ablak
     * nyitva van, a játékciklus áll.
     */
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
