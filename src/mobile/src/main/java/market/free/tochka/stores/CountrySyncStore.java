package market.free.tochka.stores;

import market.free.tochka.activity.ActivityStart;
import market.free.tochka.models.Country;

/**
 * Store handles country list API call and caches results
 */
public class CountrySyncStore {

    // Singleton pattern
    private static volatile CountrySyncStore sSoleInstance = new CountrySyncStore();
    private Country[] countries = null;

    public static CountrySyncStore getInstance() {
        return sSoleInstance;
    }

    private void fetchCountries() {
        try {
            countries = ActivityStart.APIClient.countries();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Country[] getCountries() {
        if (countries == null) {
            fetchCountries();
        }
        return countries;
    }
}
