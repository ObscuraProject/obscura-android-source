package market.free.tochka.stores;

import android.os.AsyncTask;

import androidx.arch.core.util.Function;

import java.util.Arrays;
import java.util.List;

import market.free.tochka.activity.ActivityStart;
import market.free.tochka.models.Transaction;

/**
 * Store handles store list API calls and caches results
 */
public class TransactionStore {

    // Singleton
    private static volatile TransactionStore sSoleInstance = new TransactionStore();
    private List<Transaction> transactionList;
    private Function<List<Transaction>, Void> onUpdate;
    private Function<Exception, Void> onError;

    public static TransactionStore getInstance() {
        return sSoleInstance;
    }

    public void subscribe(Function<List<Transaction>, Void> onUpdate, Function<Exception, Void> onError) {
        this.onUpdate = onUpdate;
        this.onError = onError;
    }

    public List<Transaction> getItems() {
        return transactionList;
    }

    public void performRequest() {
        new RequestTransactionAsyncTask().execute();
    }

    private class RequestTransactionAsyncTask extends AsyncTask<Void, Void, Transaction[]> {
        @Override
        protected Transaction[] doInBackground(Void... params) {
            try {
                return ActivityStart.APIClient.listTransactions();
            } catch (Exception e) {
                onError.apply(e);
                return null;
            }
        }

        @Override
        protected void onPostExecute(final Transaction[] result) {
            if (result != null) {
                transactionList = Arrays.asList(result);
            }
            onUpdate.apply(transactionList);
        }

        @Override
        protected void onPreExecute() {
        }

        @Override
        protected void onProgressUpdate(Void... values) {
        }
    }
}
