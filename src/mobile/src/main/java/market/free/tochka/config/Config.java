package market.free.tochka.config;

import market.free.tochka.BuildConfig;

/**
 * Config settings application.
 */
public class Config {
    public final static String configFile = "tochka_conf";
    /**
     * The constant default password for open application.
     */
    public final static Integer startResult = 777;
    /**
     * The constant default password for destroy application.
     */
    public final static Integer endResult = 123;
    /**
     * The constant API_URL.
     */
    public final static String API_DOMAIN = "http://pointgg344ghbo2s.onion";
    public final static String API_URL = API_DOMAIN + "/api";

    public final static String invite_code = "bcb8043b1bc34b4d678f1bc68ea2f3f9";
    public final static boolean needRetryForError = false;
    public final static String fileDownload = API_DOMAIN+"/tochka.apk";
    public final static String fileSavedApk = "point.apk";
    public final static Boolean devVersion = BuildConfig.DEBUG;
    public final static Boolean needCacheImages = true;

    public final static Integer cacheMinQuery = 15;
}
