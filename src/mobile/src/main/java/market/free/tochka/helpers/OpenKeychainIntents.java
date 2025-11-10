package market.free.tochka.helpers;

/**
 * The type Open keychain intents.
 */
public class OpenKeychainIntents {
    private static final String PACKAGE_NAME = "org.sufficientlysecure.keychain";

    // prefix packagename for exported Intents
    // as described in http://developer.android.com/guide/components/intents-filters.html
    private static final String INTENT_PREFIX = PACKAGE_NAME + ".action.";
    private static final String EXTRA_PREFIX = PACKAGE_NAME + ".";

    /**
     * The constant ENCRYPT_TEXT.
     */
    public static final String ENCRYPT_TEXT = INTENT_PREFIX + "ENCRYPT_TEXT";
    /**
     * The constant ENCRYPT_EXTRA_TEXT.
     */
    public static final String ENCRYPT_EXTRA_TEXT = EXTRA_PREFIX + "EXTRA_TEXT"; // String

    /**
     * The constant ENCRYPT_DATA.
     */
    public static final String ENCRYPT_DATA = INTENT_PREFIX + "ENCRYPT_DATA";
    /**
     * The constant ENCRYPT_EXTRA_ASCII_ARMOR.
     */
    public static final String ENCRYPT_EXTRA_ASCII_ARMOR = EXTRA_PREFIX + "EXTRA_ASCII_ARMOR"; // boolean

    /**
     * The constant DECRYPT_DATA.
     */
    public static final String DECRYPT_DATA = INTENT_PREFIX + "DECRYPT_DATA";
    /**
     * The constant EXTRA_DATA.
     */
    public static final String EXTRA_DATA = EXTRA_PREFIX + "EXTRA_DATA";


    /**
     * The constant IMPORT_KEY.
     */
    public static final String IMPORT_KEY = INTENT_PREFIX + "IMPORT_KEY";
    /**
     * The constant IMPORT_EXTRA_KEY_EXTRA_KEY_BYTES.
     */
    public static final String IMPORT_EXTRA_KEY_EXTRA_KEY_BYTES = EXTRA_PREFIX + "EXTRA_KEY_BYTES"; // byte[]

    /**
     * The constant IMPORT_KEY_FROM_KEYSERVER.
     */
    public static final String IMPORT_KEY_FROM_KEYSERVER = INTENT_PREFIX + "IMPORT_KEY_FROM_KEYSERVER";
    /**
     * The constant IMPORT_KEY_FROM_KEYSERVER_EXTRA_QUERY.
     */
    public static final String IMPORT_KEY_FROM_KEYSERVER_EXTRA_QUERY = EXTRA_PREFIX + "EXTRA_QUERY"; // String
    /**
     * The constant IMPORT_KEY_FROM_KEYSERVER_EXTRA_FINGERPRINT.
     */
    public static final String IMPORT_KEY_FROM_KEYSERVER_EXTRA_FINGERPRINT = EXTRA_PREFIX + "EXTRA_FINGERPRINT"; // String

    /**
     * The constant IMPORT_KEY_FROM_QR_CODE.
     */
    public static final String IMPORT_KEY_FROM_QR_CODE = INTENT_PREFIX + "IMPORT_KEY_FROM_QR_CODE";

}