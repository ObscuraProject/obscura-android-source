package market.free.tochka.stores;

import market.free.tochka.activity.ActivityStart;
import market.free.tochka.models.Category;

/**
 * Store handles catalog list API call and caches results
 */
public class CatalogSyncStore {

    // Singleton pattern
    private static volatile CatalogSyncStore sSoleInstance = new CatalogSyncStore();
    private Category[] categories = null;

    public static CatalogSyncStore getInstance() {
        return sSoleInstance;
    }

    private void fetchCountries() {
        try {
            categories = ActivityStart.APIClient.categories()[0].getSubcategories();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Category[] getCategories() {
        if (categories == null) {
            fetchCountries();
        }
        return categories;
    }
}
