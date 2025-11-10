package market.free.tochka.tools;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Strings {
    /**
     * String to date date.
     *
     * @param data the data
     * @return the date
     */
    public static Date stringToDate(String data){
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.S'Z'", Locale.getDefault());
        Date date;
        try {
            date = format.parse(data);
        } catch (ParseException e) {
            e.printStackTrace();
            return null;
        }
        return date;
    }

    /**
     * Date to string string.
     *
     * @param date the date
     * @return the string
     */
    public static String DateToString(Date date){
        String pattern = "MM/dd/yyyy HH:mm";
        DateFormat df = new SimpleDateFormat(pattern);
        return df.format(date);
    }

    /**
     * Up first letter string.
     *
     * @param str the str
     * @return the string
     */
    public static String capitalizeFirstLetter(String str){
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

    static boolean checkAgainstPattern(CharSequence s, CharSequence pattern) {

        if (s.length() != pattern.length()) {
            return false;
        }

        for (int i = 0; i < pattern.length(); i++) {
            char c = s.charAt(i);
            switch (pattern.charAt(i)) {
                case '#':
                    if (!Character.isDigit(c)) {
                        return false;
                    }
                    break;

                default:
                    if (c != pattern.charAt(i)) {
                        return false;
                    }
            }
        }
        return true;
    }
}
