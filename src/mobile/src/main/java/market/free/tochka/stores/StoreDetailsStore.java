package market.free.tochka.stores;

import android.os.AsyncTask;

import androidx.arch.core.util.Function;

import java.util.Map;

import market.free.tochka.activity.ActivityStart;
import market.free.tochka.helpers.SelfExpiringHashMap;
import market.free.tochka.models.StoreResponse;

/**
 * Store for save all information about stores in memory.
 */
public class StoreDetailsStore {
    private static volatile StoreDetailsStore sSoleInstance = new StoreDetailsStore();
    Map<String, StoreResponse> storeCaches;
    Function<StoreResponse, Void> onUpdate;
    Function<Exception, Void> onError;
    String storeName = "";
    public StoreDetailsStore() {
        storeCaches = new SelfExpiringHashMap<>(25200000);
    }

    public static StoreDetailsStore getInstance() {
        return sSoleInstance;
    }

    public void subscribe(Function<StoreResponse, Void> onUpdate, Function<Exception, Void> onError) {
        this.onUpdate = onUpdate;
        this.onError = onError;
    }

    public StoreResponse getItems(String storeName) {
        return storeCaches.get(storeName);
    }

    public void performRequest(String storeName) {
        this.storeName = storeName;
        new RequestStoreAsync().execute(storeName);
    }

    private class RequestStoreAsync extends AsyncTask<String, Void, StoreResponse> {
        @Override
        protected StoreResponse doInBackground(String... params) {
            try {
                if (storeCaches.containsKey(storeName)) {
                    return storeCaches.get(storeName);
                }else{
                    return ActivityStart.APIClient.store(params[0]);
                }
            } catch (Exception e) {
                onError.apply(e);
                return null;
            }
        }

        @Override
        protected void onPostExecute(final StoreResponse result) {
            if (result != null) {
                storeCaches.put(storeName, result);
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
