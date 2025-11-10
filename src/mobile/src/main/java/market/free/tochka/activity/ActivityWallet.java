package market.free.tochka.activity;

import android.app.Fragment;
import android.app.FragmentManager;
import android.app.FragmentTransaction;
import android.content.Context;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.navigation.NavigationView;

import market.free.tochka.fragments.FragmentWalletList;
import market.free.tochka.R;
import market.free.tochka.tools.UserPersistentStorage;

import static market.free.tochka.tools.BottomMenuHelper.initBottomMenu;
import static market.free.tochka.tools.Theming.applyTheme;
import static market.free.tochka.tools.UIHelper.checkSecuredActivity;
import static market.free.tochka.tools.UIHelper.setupDrawer;
import static market.free.tochka.tools.UIHelper.setupNonScreenShot;

/**
 * Activity for show wallets.
 */
public class ActivityWallet extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    Context cnt;
    LinearLayout progressLoader;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setupNonScreenShot(this);

        setContentView(R.layout.activity_wallet);

        ActivityStart.workData.setCurrentActivity(this.getClass().toString());

        cnt = getApplicationContext();

        setupDrawer(getApplicationContext(), this);

        progressLoader = findViewById(R.id.linlaHeaderProgress);
        progressLoader.setVisibility(View.VISIBLE);

        new RequestWalletInfoAsync().execute("");

        initBottomMenu(this, getString(R.string.menu_wallet));

        applyTheme(this, null, cnt);
    }

    /**
     * Load fragment.
     */
    void loadFragment() {
        FragmentManager fm = getFragmentManager();
        FragmentTransaction fragmentTransaction = fm.beginTransaction();

        Fragment fragment = new FragmentWalletList();
        fragmentTransaction.replace(R.id.walletMainFragment, fragment);

        fragmentTransaction.commit();
    }

    public void onBackPressed() {
        super.onBackPressed();
    }

    @Override
    public boolean onNavigationItemSelected(MenuItem item) {
        //setMenuClick(getApplicationContext(),this,item);
        return true;
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        checkSecuredActivity(this);
    }

    /**
     * Request all wallets info from server async.
     */
    private class RequestWalletInfoAsync extends AsyncTask<String, Void, Boolean> {

        @Override
        protected Boolean doInBackground(String... params) {
            return UserPersistentStorage.updateWalletInfo(cnt);
        }

        @Override
        protected void onPostExecute(Boolean getData) {
            boolean failed = false;
            if (getData) {
                try {
                    loadFragment();

                    progressLoader.setVisibility(View.GONE);
                } catch (Exception e) {
                    e.printStackTrace();
                    failed = true;
                }
            } else {
                failed = true;
            }
            if (failed) {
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
}
