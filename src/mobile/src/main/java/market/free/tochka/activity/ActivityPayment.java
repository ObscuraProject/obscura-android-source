package market.free.tochka.activity;

import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.tabs.TabLayout;

import java.util.Timer;

import market.free.tochka.config.Config;
import market.free.tochka.fragmentadapters.FragmentPaymentsAdapter;
import market.free.tochka.R;
import market.free.tochka.models.Transaction;
import market.free.tochka.models.TransactionQuery;

import static market.free.tochka.tools.BottomMenuHelper.initBottomMenu;
import static market.free.tochka.tools.FileSystem.readStringConfig;
import static market.free.tochka.tools.FileSystem.writeStringConfig;
import static market.free.tochka.tools.Theming.applyTheme;
import static market.free.tochka.tools.UIHelper.addKeyboardListener;
import static market.free.tochka.tools.UIHelper.checkSecuredActivity;
import static market.free.tochka.tools.UIHelper.setupNonScreenShot;

/**
 * Activity showing current payment.
 */
public class ActivityPayment extends AppCompatActivity {

    public Context cnt;
    public Transaction pItem = null;
    LinearLayout paymentMainContent;
    RelativeLayout linlaHeaderProgress;
    AppCompatActivity app;

    Timer timer = new Timer();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setupNonScreenShot(this);

        setContentView(R.layout.activity_payment);

        ActivityStart.workData.setCurrentActivity(this.getClass().toString());

        setTitle(readStringConfig(getApplicationContext(), "cur_txid"));

        cnt = getApplicationContext();

        paymentMainContent = findViewById(R.id.paymentMainContent);
        linlaHeaderProgress = findViewById(R.id.linlaHeaderProgress);

        //tabs

        initBottomMenu(this, getString(R.string.menu_payments));

        addKeyboardListener(this, R.id.paymentMainContent);

        overridePendingTransition(R.anim.fadeout, R.anim.fadein);

        new LongOperation().execute();
        app = this;
        applyTheme(this, null, cnt);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                onBackPressed();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    public Timer getTimer() {
        return timer;
    }

    @Override
    public void onBackPressed() {
        Intent intentApp = new Intent(getApplicationContext(), ActivityPayments.class);
        startActivity(intentApp);
        finish();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        checkSecuredActivity(this);
    }

    private class LongOperation extends AsyncTask<Void, Void, Boolean> {

        @Override
        protected Boolean doInBackground(Void... params) {
            String txid = readStringConfig(cnt, "cur_txid");
            try {
                TransactionQuery transactionQuery = ActivityStart.APIClient.getTransaction(txid);
                pItem = transactionQuery.getTransaction();
                writeStringConfig(cnt,"cur_msgt",transactionQuery.getMessagesThread().getMessages().toString());
                return true;
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
        }

        @Override
        protected void onPostExecute(final Boolean result) {
            if (result) {
                linlaHeaderProgress.setVisibility(View.GONE);
                paymentMainContent.setVisibility(View.VISIBLE);

                ViewPager viewPager = findViewById(R.id.viewpager);
                viewPager.setAdapter(
                        new FragmentPaymentsAdapter(getSupportFragmentManager(), ActivityPayment.this));

                TabLayout tabLayout = findViewById(R.id.sliding_tabs);
                tabLayout.setupWithViewPager(viewPager);
                applyTheme(app, null, cnt);
            } else {
                if (Config.needRetryForError)
                    if (this.getClass().toString().split("\\$")[0].equals(ActivityStart.workData.getCurrentActivity())) {
                        startActivity(getIntent());
                        finishAffinity();
                    }
            }
        }

        @Override
        protected void onPreExecute() {
        }

        @Override
        protected void onProgressUpdate(Void... values) {
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        timer.cancel();
        finishAffinity();
    }
}
