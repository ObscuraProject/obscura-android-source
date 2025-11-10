package market.free.tochka.activity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.arch.core.util.Function;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;

import market.free.tochka.config.Config;
import market.free.tochka.fragmentadapters.FragmentStoreAdapter;
import market.free.tochka.R;
import market.free.tochka.models.StoreResponse;
import market.free.tochka.stores.StoreDetailsStore;

import static market.free.tochka.tools.BottomMenuHelper.initBottomMenu;
import static market.free.tochka.tools.Theming.applyTheme;
import static market.free.tochka.tools.UIHelper.checkSecuredActivity;
import static market.free.tochka.tools.UIHelper.setupNonScreenShot;

/**
 * Activity showing store information with all tabs.
 */
public class ActivityStore extends AppCompatActivity {
    public String store;
    LinearLayout storeMainContent;
    RelativeLayout rlHeaderProgress;
    FloatingActionButton fabCreateTicket;
    Function<StoreResponse, Void> onUpdateDatabase = input -> {
        rlHeaderProgress.setVisibility(View.GONE);
        storeMainContent.setVisibility(View.VISIBLE);

        ViewPager viewPager = findViewById(R.id.viewpager);
        viewPager.setAdapter(
                new FragmentStoreAdapter(getSupportFragmentManager(), ActivityStore.this));

        TabLayout tabLayout = findViewById(R.id.sliding_tabs);
        tabLayout.setupWithViewPager(viewPager);
        try {
            TabLayout.Tab tab = tabLayout.getTabAt(2);
            tab.select();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    };
    Function<Exception, Void> onErrorException = new Function<Exception, Void>() {
        @Override
        public Void apply(Exception input) {
            input.printStackTrace();

            runOnUiThread(() -> rlHeaderProgress.setVisibility(View.GONE));

            if (Config.needRetryForError)
                if (this.getClass().toString().split("\\$")[0].equals(ActivityStart.workData.getCurrentActivity())) {
                    startActivity(getIntent());
                    finishAffinity();
                }

            return null;
        }
    };
    private Context cnt;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setupNonScreenShot(this);

        setContentView(R.layout.activity_store);

        ActivityStart.workData.setCurrentActivity(this.getClass().toString());

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        cnt = getApplicationContext();

        store = getIntent().getExtras().getString("store_name");

        fabCreateTicket = findViewById(R.id.fabAddItemStore);
        if (store.equals(ActivityStart.workData.getLogin())) {
            fabCreateTicket.setVisibility(View.VISIBLE);
            fabCreateTicket.setOnClickListener(v -> {
                Intent intentApp = new Intent(cnt, ActivityStoreItemEdit.class);
                Bundle bundle = new Bundle();
                bundle.putString("type", "new");
                intentApp.putExtras(bundle);
                startActivity(intentApp);
            });
        }

        setTitle("@" + store);

        initBottomMenu(this, getString(R.string.menu_stores));

        storeMainContent = findViewById(R.id.storeMainContent);
        rlHeaderProgress = findViewById(R.id.linlaHeaderProgress);

        StoreDetailsStore.getInstance().subscribe(onUpdateDatabase, onErrorException);
        StoreDetailsStore.getInstance().performRequest(store);

        applyTheme(this, null, cnt);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                onBackPressed();
                return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        checkSecuredActivity(this);
    }

    public void onBackPressed() {
        finish();
        //super.onBackPressed();
    }
}
