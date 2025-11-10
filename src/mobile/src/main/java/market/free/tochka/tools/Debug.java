package market.free.tochka.tools;

import android.util.Log;

import static market.free.tochka.config.Config.devVersion;

/**
 * Debug (helper class).
 */
public class Debug {
    /**
     * Function show log string to logcat console
     *
     */
    public static void log(final String text){
        if(devVersion && text.length()>0) {
            Log.d("Tochka debug ::: ", text);
        }
    }
}
