package market.free.tochka.stores;

import android.graphics.Bitmap;

import java.util.HashMap;
import java.util.Map;

import market.free.tochka.activity.ActivityStart;

/**
 * Store handles category image API calls and caches them
 */
public class CategoryImageSyncStore {

    // Singleton
    private static volatile CategoryImageSyncStore sSoleInstance = new CategoryImageSyncStore();
    Map<String, Bitmap> imageCategories = new HashMap<>();

    public static CategoryImageSyncStore getInstance() {
        return sSoleInstance;
    }

    public Bitmap getCategoryImage(String path, Integer width, Integer height) {
        if (imageCategories.containsKey(path)) {
            return imageCategories.get(path);
        }

        try {
            Bitmap bitmap = ActivityStart.APIClient.getImageCategory(path, width, height);
            imageCategories.put(path, bitmap);
            return bitmap;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
