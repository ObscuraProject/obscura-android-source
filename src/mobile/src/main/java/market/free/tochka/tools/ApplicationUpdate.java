package market.free.tochka.tools;

import android.content.Context;
import android.content.pm.PackageInfo;

import market.free.tochka.activity.ActivityStart;
import market.free.tochka.helpers.Version;
import market.free.tochka.models.APIMobileAppResponse;

import static market.free.tochka.tools.Debug.log;

public class ApplicationUpdate {
    /**
     * Get version for current apk.
     *
     * @param cnt the cnt
     * @return the string
     */
    public static String getInstalledAppVersion(Context cnt){
        String versionName = "0.0.0";
        try {
            PackageInfo pinfo = cnt.getPackageManager().getPackageInfo(cnt.getPackageName(), 0);
            versionName = pinfo.versionName;
        }catch (Exception e){
            e.printStackTrace();
        }
        log(versionName);
        return versionName;
    }

    /**
     * Get new version from server.
     *
     * @return the string
     */
    public static String getRemoteAppVersion(){
        APIMobileAppResponse upd;
        try {
            upd = ActivityStart.APIClient.getLastVersion();
            return upd.getCurrent_version();
        }catch (Exception e){
            e.printStackTrace();
            return "0.0.0";
        }
    }

    /**
     * Function for check need update application.
     *
     * @param cnt the cnt
     * @return the boolean
     */
    public static boolean appCanBeUpdated(Context cnt){
        Version current = new Version(getInstalledAppVersion(cnt));
        Version next = new Version(getRemoteAppVersion());
        return current.compareTo(next) == -1;
    }
}
