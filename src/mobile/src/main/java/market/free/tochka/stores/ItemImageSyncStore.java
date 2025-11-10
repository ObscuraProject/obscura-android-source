package market.free.tochka.stores;

import android.graphics.Bitmap;

import java.util.HashMap;
import java.util.Map;

import market.free.tochka.activity.ActivityStart;

/**
 * Store handles item image API calls and caches them
 */
public class ItemImageSyncStore {
    // Singleton
    private static volatile ItemImageSyncStore sSoleInstance = new ItemImageSyncStore();
    private Map<String, Bitmap> imageItems = new HashMap<>();

    public static ItemImageSyncStore getInstance() {
        return sSoleInstance;
    }

    public Bitmap getImageItem(String path) {

        if (imageItems.containsKey(path)) {
            return imageItems.get(path);
        }

        try {
            Bitmap bitmap = ActivityStart.APIClient.getImageFullPath(path);
            imageItems.put(path, bitmap);
            return bitmap;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
