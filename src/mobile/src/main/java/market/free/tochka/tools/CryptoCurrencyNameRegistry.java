package market.free.tochka.tools;

/**
 * Maps crypto long name to crypto abbreviation
 */
public class CryptoCurrencyNameRegistry {
    /**
     * Get short coin name string.
     *
     */
    public static String getShortCoinName(String name, Boolean firstUpper, Boolean allUpper){
        String result = "";
        switch (name.toLowerCase()){
            case "bitcoin":
                result = "btc";
                break;
            case "ethereum":
                result = "eth";
                break;
        }
        if(firstUpper){
            result = Strings.capitalizeFirstLetter(result);
        }
        if(allUpper){
            result = result.toUpperCase();
        }
        return result;
    }
}
