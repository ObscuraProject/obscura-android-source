package market.free.tochka.stores;

import android.os.AsyncTask;

import androidx.arch.core.util.Function;

import java.util.Map;

import market.free.tochka.activity.ActivityStart;
import market.free.tochka.helpers.SelfExpiringHashMap;
import market.free.tochka.models.Item;

/**
 * Store handles item API calls and caches results
 */
public class ItemStore {
    private static volatile ItemStore sSoleInstance = new ItemStore();
    Map<String, Item> productItemCaches;
    Function<Item, Void> onUpdate;
    Function<Exception, Void> onError;
    String vendor = "", uuid = "";
    public ItemStore() {
        productItemCaches = new SelfExpiringHashMap<>(25200000);
    }

    public static ItemStore getInstance() {
        return sSoleInstance;
    }

    public void subscribe(Function<Item, Void> onUpdate, Function<Exception, Void> onError) {
        this.onUpdate = onUpdate;
        this.onError = onError;
    }


    public void performRequest(String vendor, String uuid) {
        this.vendor = vendor;
        this.uuid = uuid;
        String hash = getHash(vendor, uuid);
        if (productItemCaches.containsKey(hash)) {
            onUpdate.apply(productItemCaches.get(hash));
        } else {
            new RequesItemAsync().execute();
        }
    }

    private String getHash(String vendor, String uuid) {
        return vendor + uuid;
    }

    private class RequesItemAsync extends AsyncTask<Void, Void, Item> {
        @Override
        protected Item doInBackground(Void... params) {
            try {
                return ActivityStart.APIClient.item(vendor, uuid);
            } catch (Exception e) {
                onError.apply(e);
                return null;
            }
        }

        @Override
        protected void onPostExecute(final Item result) {
            if (result != null) {
                productItemCaches.put(getHash(vendor, uuid), result);
            }
            onUpdate.apply(result);
        }

        @Override
        protected void onPreExecute() {
        }

        @Override
        protected void onProgressUpdate(Void... values) {
        }
    }
}
