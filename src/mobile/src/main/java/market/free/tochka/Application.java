package market.free.tochka;

import android.os.StrictMode;

import androidx.multidex.MultiDexApplication;

import info.guardianproject.netcipher.proxy.OrbotHelper;

/**
 * The type Point application.
 */
public class Application extends MultiDexApplication {

    @Override
    public void onCreate() {
        super.onCreate();

        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
        StrictMode.setThreadPolicy(policy);

        OrbotHelper.get(this).statusTimeout(60000).init();
        OrbotHelper.requestStartTor(this);

    }
}