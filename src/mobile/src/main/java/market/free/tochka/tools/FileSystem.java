package market.free.tochka.tools;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Environment;
import android.util.Base64;

import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import market.free.tochka.config.Config;

/**
 * File system helper class. Working with local database. (saving,reading temp variables)
 */
public class FileSystem {
    /**
     * Get path to external storage
     */
    public static String getSDPath(){
        File sdCard = Environment.getExternalStorageDirectory();
        return sdCard.getAbsoluteFile()+"/";
    }

    /**
     * Get path to Downloads
     */
    public static String getDownloadPath(){
        return Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getAbsolutePath() + "/";
    }

    public static void writeByteArraysToFile(String fileName, byte[] content) throws IOException {
        File file = new File(getDownloadPath() + fileName);
        BufferedOutputStream writer = new BufferedOutputStream(new FileOutputStream(file));
        writer.write(content);
        writer.flush();
        writer.close();
    }

    public static String readStringConfig(final Context cnt, final String key){
        SharedPreferences settings = cnt.getSharedPreferences(Config.configFile, 0);
        return settings.getString(key, "");
    }

    public static void writeStringConfig(final Context cnt,final String key, final String value){
        SharedPreferences settings = cnt.getSharedPreferences(Config.configFile, 0);
        SharedPreferences.Editor editor = settings.edit();
        editor.putString(key, value);
        editor.commit();
    }

    public static Bitmap readBitmapConfig(final Context cnt, final String key){
        String base = readStringConfig(cnt,key);
        Bitmap bp = null;
        if (base.length()==0)
            return null;

        try {
            byte[] imageAsBytes = Base64.decode(base.getBytes(),Base64.DEFAULT);
            bp = BitmapFactory.decodeByteArray(imageAsBytes, 0, imageAsBytes.length);
        }catch (Exception e){
            e.printStackTrace();
        }
        return bp;
    }

    public static void writeBitmapConfig(final Context cnt,final String key, final Bitmap value){
        String encoded = "";
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            value.compress(Bitmap.CompressFormat.PNG, 100, baos);
            byte[] b = baos.toByteArray();
            encoded = Base64.encodeToString(b, Base64.DEFAULT);
        }catch(Exception ignored){

        }
        writeStringConfig(cnt,key,encoded);
    }

    public static int readIntConfig(final Context cnt,final String key){
        SharedPreferences settings = cnt.getSharedPreferences(Config.configFile, 0);
        return settings.getInt(key, 0);
    }

    public static void writeIntConfig(final Context cnt,final String key, final int value){
        SharedPreferences settings = cnt.getSharedPreferences(Config.configFile, 0);
        SharedPreferences.Editor editor = settings.edit();
        editor.putInt(key, value);
        editor.commit();
    }
}
