package nhf.save;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;

/**
 * A mentések JSON fájlba írását és visszaolvasását végző segédosztály.
 *
 * <p>A szerializálást a Gson könyvtár végzi a {@link SaveData} publikus mezői
 * alapján, tagolt (pretty printing) formában. A fájlkezelés klasszikus
 * bájtfolyamokkal ({@link FileOutputStream}, {@link FileInputStream}) és
 * UTF-8 kódolású író-, illetve olvasócsomagolással történik. A folyamokat
 * {@code try}/{@code finally} blokk zárja le hiba esetén is, betöltéskor pedig
 * egy {@code catch} ág a Gson szintaktikai hibáját {@link IOException}
 * kivétellé alakítja, így a hívónak csak egyféle ellenőrzött kivételt kell
 * kezelnie.
 */
public class SaveManager {
    /** Alapértelmezett konstruktor. Az osztály csak statikus metódusokat tartalmaz, ezért nem kell példányosítani. */
    public SaveManager() {
    }

    /** A közös Gson példány tagolt kimenettel, hogy a mentési fájl szövegszerkesztőben is olvasható legyen. */
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    /**
     * JSON formátumban, UTF-8 kódolással kiírja a mentési adatokat a megadott fájlba.
     *
     * <p>Ha a fájl már létezik, felülírja. Az írót a {@code finally} blokk akkor is
     * lezárja, ha az írás közben hiba történik.
     *
     * @param data a kiírandó mentési adatok
     * @param file a célfájl
     * @throws IOException ha a fájl nem hozható létre vagy nem írható
     */
    public static void save(SaveData data, File file)throws IOException{
        OutputStream os = new FileOutputStream(file);
        OutputStreamWriter osw = new OutputStreamWriter(os,"UTF-8");
        try{
            String json = GSON.toJson(data);
            osw.write(json);
        }finally{
            osw.close();
        }
    }
    /**
     * Beolvas egy mentést a megadott, UTF-8 kódolású JSON fájlból.
     *
     * <p>A beolvasott adatok tartalmát nem ellenőrzi; azt, hogy a listák
     * illeszkednek-e a pályához, a {@link nhf.core.GameWorld#fromSaveData(SaveData)}
     * dönti el. Az olvasót a {@code finally} blokk minden esetben lezárja.
     *
     * @param file a beolvasandó mentési fájl
     * @return a fájlból visszaállított mentési adatok, soha nem {@code null}
     * @throws IOException ha a fájl nem nyitható meg vagy nem olvasható, ha üres
     *         ({@code "Read file is empty"} üzenettel), vagy ha nem érvényes JSON
     *         ({@code "Json file damaged"} üzenettel, okként az eredeti Gson
     *         kivétellel)
     */
    public static SaveData load(File file)throws IOException{
        FileInputStream fis = new FileInputStream(file);
        InputStreamReader isr = new InputStreamReader(fis,"UTF-8");
        try{
            SaveData data = GSON.fromJson(isr, SaveData.class);
            if(data == null){
                throw new IOException("Read file is empty");
            }
            return data;
        }catch(JsonSyntaxException j){
            IOException e = new IOException("Json file damaged");
            e.initCause(j);
            throw e;
        }
        finally{
            isr.close();
        }
    }
}
