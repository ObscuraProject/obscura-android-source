package market.free.tochka.activity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.RelativeLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.arch.core.util.Function;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.navigation.NavigationView;

import java.util.List;

import market.free.tochka.adapters.PaymentsAdapter;
import market.free.tochka.config.Config;
import market.free.tochka.R;
import market.free.tochka.helpers.SpacesItemDecoration;
import market.free.tochka.models.Transaction;
import market.free.tochka.stores.TransactionStore;

import static market.free.tochka.tools.BottomMenuHelper.initBottomMenu;
import static market.free.tochka.tools.Theming.applyTheme;
import static market.free.tochka.tools.UIHelper.checkSecuredActivity;
import static market.free.tochka.tools.UIHelper.setupDrawer;
import static market.free.tochka.tools.UIHelper.setupNonScreenShot;

/**
 * Activity show all payments.
 */
public class ActivityPayments extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    static List<Transaction> pitems;
    static RecyclerView listRecycle;
    static Context cnt;
    RelativeLayout linlaHeaderProgress;
    Function<List<Transaction>, Void> onUpdateDatabase = input -> {
        linlaHeaderProgress.setVisibility(View.GONE);

        if (input != null) {
            pitems = input;

            PaymentsAdapter newAdapter = new PaymentsAdapter(cnt, input);
            LinearLayoutManager layoutManager = new LinearLayoutManager(cnt);
            listRecycle.setLayoutManager(layoutManager);
            listRecycle.setItemAnimator(new DefaultItemAnimator());
            listRecycle.setAdapter(newAdapter);

            listRecycle.setVisibility(View.VISIBLE);
        }

        return null;
    };
    Function<Exception, Void> onErrorException = new Function<Exception, Void>() {
        @Override
        public Void apply(Exception input) {
            input.printStackTrace();
            runOnUiThread(() -> linlaHeaderProgress.setVisibility(View.GONE));
            return null;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setupNonScreenShot(this);

        setContentView(R.layout.activity_payments);

        ActivityStart.workData.setCurrentActivity(this.getClass().toString());

        setupDrawer(getApplicationContext(), this);

        linlaHeaderProgress = findViewById(R.id.linlaHeaderProgress);

        cnt = getApplicationContext();

        listRecycle = findViewById(R.id.paymentsRecycle);
        int spacingInPixels = 15;
        listRecycle.addItemDecoration(new SpacesItemDecoration(spacingInPixels));

        initBottomMenu(this, getString(R.string.menu_payments));

        TransactionStore.getInstance().subscribe(onUpdateDatabase, onErrorException);
        TransactionStore.getInstance().performRequest();

        overridePendingTransition(R.anim.fadeout, R.anim.fadein);

        applyTheme(this, null, getApplicationContext());
    }

    private void showError(final Exception err) {

        final ActivityPayments activity = this;

        activity.runOnUiThread(new Runnable() {
            public void run() {
                //Toast.makeText(activity, err.toString(), Toast.LENGTH_LONG).show();

                if (Config.needRetryForError)
                    if (this.getClass().toString().split("\\$")[0].equals(ActivityStart.workData.getCurrentActivity())) {
                        Intent intentApp = new Intent(getApplicationContext(), ActivityPayments.class);
                        startActivity(intentApp);
                        finish();
                    }
            }
        });
    }

    @Override
    public void onBackPressed() {
        Intent intentApp = new Intent(getApplicationContext(), ActivitySerp.class);
        startActivity(intentApp);
        finish();
    }

    @Override
    public boolean onNavigationItemSelected(MenuItem item) {
        return true;
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        checkSecuredActivity(this);
    }
}
