package market.free.tochka.stores;

import android.os.AsyncTask;

import androidx.arch.core.util.Function;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Objects;

import market.free.tochka.activity.ActivityStart;
import market.free.tochka.helpers.SelfExpiringHashMap;
import market.free.tochka.helpers.SelfExpiringMap;
import market.free.tochka.models.SERPItemStoreCollection;
import market.free.tochka.models.SERPQuery;
import market.free.tochka.models.SERPResponse;

/**
 * Store handles SERP API calls and caches results
 * <p>
 * Store is singleton object. Store asynchronously handles API calls.
 * Activities subscribe for onUpdate and onError events.
 */
public class SERPItemStore {

    // Singleton pattern
    private static volatile SERPItemStore sSoleInstance = new SERPItemStore();
    // fields
    private SelfExpiringMap<SERPQuery, SERPItemStoreCollection> serpCached;
    private HashMap<SERPQuery, Function<SERPItemStoreCollection, Void>> onUpdateMap = new HashMap<>();
    private HashMap<SERPQuery, Function<Exception, Void>> onErrorMap = new HashMap<>();
    // Constructor
    public SERPItemStore() {
        // timed hash map with 25 minutes object lifetime
        serpCached = new SelfExpiringHashMap<>(25200000);
    }

    public static SERPItemStore getInstance() {
        return sSoleInstance;
    }

    // Event subscriptions
    public void subscribe(SERPQuery serpQuery, Function<SERPItemStoreCollection, Void> onUpdate, Function<Exception, Void> onError) {
        onUpdateMap.put(serpQuery, onUpdate);
        onErrorMap.put(serpQuery, onError);
    }

    public void unsubscribe(SERPQuery serpQuery) {
        onUpdateMap.remove(serpQuery);
        onErrorMap.remove(serpQuery);
    }


    public void performRequest(SERPQuery serpQuery, Integer page) {
        if (serpCached.containsKey(serpQuery) && Objects.requireNonNull(serpCached.get(serpQuery)).getPagesFetched().equals(page + 1)) {
            onUpdateMap.get(serpQuery).apply(serpCached.get(serpQuery));
            return;
        }
        new RequestSERPAsyncTask(serpQuery, page).execute();
    }

    public void reset(SERPQuery serpQuery) {
        serpCached.remove(serpQuery);
    }

    private class RequestSERPAsyncTask extends AsyncTask<Void, Void, SERPResponse> {
        private SERPQuery serpQuery;
        private Integer page;

        public RequestSERPAsyncTask(SERPQuery serpQuery, Integer page) {
            this.serpQuery = serpQuery;
            this.page = page;
        }

        @Override
        protected SERPResponse doInBackground(Void... params) {
            try {
                return ActivityStart.APIClient.serp(
                        page, serpQuery.sortOrder, serpQuery.shippingFrom, serpQuery.shippingTo,
                        serpQuery.category, serpQuery.isDomestic);
            } catch (Exception e) {
                onErrorMap.get(serpQuery).apply(e);
                return null;
            }
        }

        @Override
        protected void onPostExecute(final SERPResponse result) {
            SERPItemStoreCollection serpItemStoreCollection;
            if (serpCached.containsKey(serpQuery)) {
                serpItemStoreCollection = new SERPItemStoreCollection(serpCached.get(serpQuery).getItems(), result.pages, page);
                serpItemStoreCollection.addItems(Arrays.asList(result.items), page + 1);
            } else {
                serpItemStoreCollection = new SERPItemStoreCollection(Arrays.asList(result.items), result.pages, page + 1);
            }

            serpCached.put(new SERPQuery(serpQuery), serpItemStoreCollection);
            onUpdateMap.get(serpQuery).apply(serpItemStoreCollection);
        }

        @Override
        protected void onProgressUpdate(Void... values) {
        }
    }
}