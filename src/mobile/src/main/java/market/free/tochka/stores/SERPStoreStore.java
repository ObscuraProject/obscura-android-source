package market.free.tochka.stores;

import android.os.AsyncTask;

import androidx.arch.core.util.Function;

import java.util.Arrays;
import java.util.Map;

import market.free.tochka.activity.ActivityStart;
import market.free.tochka.helpers.SelfExpiringHashMap;
import market.free.tochka.models.StoreListResponse;
import market.free.tochka.models.StoreListStoreCollection;

/**
 * Store handles store list API calls and caches results
 * <p>
 * Store is singleton object. Store asynchronously handles API calls.
 * Activities subscribe for onUpdate and onError events.
 */
public class SERPStoreStore {

    // Singleton
    private static volatile SERPStoreStore sSoleInstance = new SERPStoreStore();
    private Map<Integer, StoreListStoreCollection> storesCaches;
    private Function<StoreListStoreCollection, Void> onUpdate;
    private Function<Exception, Void> onError;
    public SERPStoreStore() {
        storesCaches = new SelfExpiringHashMap<>(25200000);
    }

    public static SERPStoreStore getInstance() {
        return sSoleInstance;
    }

    // TODO: make same signature as SERPItemStore
    public void performRequest(Integer page) {
        boolean needRequest = false;
        if (storesCaches.containsKey(1)) {
            if (storesCaches.get(1).page.equals(page)) {
                onUpdate.apply(storesCaches.get(1));
            } else {
                needRequest = true;
            }
        } else {
            needRequest = true;
        }
        if (needRequest) {
            new RequestStoresAsyncTask().execute(page);
        }
    }

    public void subscribe(Function<StoreListStoreCollection, Void> onUpdate, Function<Exception, Void> onError) {
        this.onUpdate = onUpdate;
        this.onError = onError;
    }

    private class RequestStoresAsyncTask extends AsyncTask<Integer, Void, StoreListResponse> {
        @Override
        protected StoreListResponse doInBackground(Integer... params) {
            try {
                return ActivityStart.APIClient.stores(params[0]);
            } catch (Exception e) {
                onError.apply(e);
                return null;
            }
        }

        @Override
        protected void onPostExecute(final StoreListResponse result) {
            StoreListStoreCollection storeListStoreCollection = null;
            if (result != null) {
                if (storesCaches.containsKey(1)) {
                    storeListStoreCollection = new StoreListStoreCollection(storesCaches.get(1).items, result.pages, result.page);
                    storeListStoreCollection.addItems(Arrays.asList(result.items), result.page);
                } else {
                    storeListStoreCollection = new StoreListStoreCollection(Arrays.asList(result.items), result.pages, result.page);
                }

                storesCaches.put(1, storeListStoreCollection);
            }
            onUpdate.apply(storeListStoreCollection);

        }

        @Override
        protected void onProgressUpdate(Void... values) {
        }
    }

}
