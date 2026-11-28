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

public class SaveManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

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
