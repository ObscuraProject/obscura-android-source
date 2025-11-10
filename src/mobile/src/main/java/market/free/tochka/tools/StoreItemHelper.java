package market.free.tochka.tools;

import android.content.Context;

import org.json.JSONArray;

import market.free.tochka.models.Store;

import static market.free.tochka.tools.FileSystem.readStringConfig;
import static market.free.tochka.tools.FileSystem.writeStringConfig;

/**
 * Class for work with favorite elements from shop (add, del, etc)
 */
public class StoreItemHelper {
    /**
     * The Tag save.
     */
    static String tag_save = "favshopitems";

    /**
     * Have shop item favorite boolean.
     *
     * @param cnt the cnt
     * @return the boolean
     */
    public static boolean haveShopItemFavorite(Context cnt){
        String json = readStringConfig(cnt,tag_save);
        try {
            JSONArray ja = new JSONArray(json);
            return ja.length() > 0;
        }catch (Exception e){
            return false;
        }
    }

    /**
     * Really favorite item shop boolean.
     *
     * @param cnt  the cnt
     * @param uuid the uuid
     * @return the boolean
     */
    public static boolean reallyFavoriteItemShop(Context cnt, String uuid){
        String json = readStringConfig(cnt,tag_save);
        try {
            JSONArray ja = new JSONArray(json);
            if(ja.length()>0){
                for(int i=0;i<ja.length();i++){
                    if(ja.getString(i).contains(":::"+uuid+":::")){
                        return true;
                    }
                }
                return false;
            }else{
                return false;
            }
        }catch (Exception e){
            return false;
        }
    }

    /**
     * Add fav item shop.
     *
     * @param cnt  the cnt
     * @param uuid the uuid
     */
    public static void addFavItemShop(Context cnt, String uuid){
        String json = readStringConfig(cnt,tag_save);
        try {
            JSONArray ja = new JSONArray(json);
            if(ja.length()>0){
                boolean flag_add = true;
                for(int i=0;i<ja.length();i++){
                    if(ja.getString(i).equals(uuid)){
                        flag_add = false;
                    }
                }
                if(flag_add)
                    ja.put(uuid);
            }else{
                ja.put(uuid);
            }
            writeStringConfig(cnt,tag_save,ja.toString());
        }catch (Exception e){
            json = new JSONArray().put(uuid).toString();
            if(json.length()>0) {
                writeStringConfig(cnt, tag_save, json);
            }
        }
    }

    /**
     * Remove fav item shop.
     *
     * @param cnt  the cnt
     * @param uuid the uuid
     */
    public static void removeFavItemShop(Context cnt, String uuid){
        String json = readStringConfig(cnt,tag_save);
        try {
            JSONArray ja = new JSONArray(json);
            if(ja.length()>0){
                for(int i=0;i<ja.length();i++){
                    if(ja.getString(i).contains(":::"+uuid+":::")){
                        ja.remove(i);
                    }
                }
            }
            writeStringConfig(cnt,tag_save,ja.toString());
        }catch (Exception e){
            json = new JSONArray().toString();
            if(json.length()>0) {
                writeStringConfig(cnt, tag_save, json);
            }
        }
    }

    /**
     * Remove all item shop.
     *
     * @param cnt the cnt
     */
    public static void removeAllItemShop(Context cnt){
        try {
            String json = new JSONArray().toString();
            writeStringConfig(cnt, tag_save, json);
        }catch (Exception ignored){

        }
    }

    /**
     * Get fav item shop shop item fav [ ].
     *
     * @param cnt the cnt
     * @return the shop item fav [ ]
     */
    public static Store[] getFavItemShop(Context cnt){
        String json = readStringConfig(cnt,tag_save);
        Store[] siv = null;
        try{
            JSONArray ja = new JSONArray(json);
            siv = new Store[ja.length()];
            for(int i=0;i<ja.length();i++){
                Store csiv = new Store();
                csiv.setUuid(ja.getString(i).split(":::")[1]);
                siv[i] = csiv;
            }
            return siv;
        }catch (Exception e){
            return null;
        }
    }

    /**
     * Get fav item shop string shop item fav [ ].
     *
     * @param cnt the cnt
     * @return the shop item fav [ ]
     */
    public static Store[] getFavItemShopString(Context cnt){
        String json = readStringConfig(cnt,tag_save);
        Store[] siv = null;
        try{
            JSONArray ja = new JSONArray(json);
            siv = new Store[ja.length()];
            for(int i=0;i<ja.length();i++){
                Store csiv = new Store();
                csiv.setUuid(ja.getString(i));
                siv[i] = csiv;
            }
            return siv;
        }catch (Exception e){
            return null;
        }
    }
}
