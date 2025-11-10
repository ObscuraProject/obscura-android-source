package market.free.tochka.stores;

import android.graphics.Bitmap;

import java.util.HashMap;
import java.util.Map;

import market.free.tochka.activity.ActivityStart;

/**
 * Store handles user avatar API calls and caches them
 */
public class UserAvatarSyncStore {
    // Singleton
    private static volatile UserAvatarSyncStore sSoleInstance = new UserAvatarSyncStore();
    Map<String, Bitmap> imageUserAvatar = new HashMap<>();

    public static UserAvatarSyncStore getInstance() {
        return sSoleInstance;
    }

    public Bitmap getImageUserAvatar(String login) {
        if (imageUserAvatar.containsKey(login)) {
            return imageUserAvatar.get(login);
        }

        try {
            Bitmap bitmap = ActivityStart.APIClient.getUserAvatar(login);
            imageUserAvatar.put(login, bitmap);
            return bitmap;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
