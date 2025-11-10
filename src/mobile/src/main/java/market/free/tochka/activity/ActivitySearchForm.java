package market.free.tochka.activity;

import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Switch;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatAutoCompleteTextView;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.navigation.NavigationView;

import java.util.Collections;
import java.util.List;
import java.util.Vector;

import market.free.tochka.adapters.FavRollAdapter;
import market.free.tochka.config.ConfigKeys;
import market.free.tochka.R;
import market.free.tochka.tools.ApplicationUpdate;
import market.free.tochka.tools.UserPersistentStorage;
import market.free.tochka.helpers.SpacesItemDecorationHorizontalOnly;
import market.free.tochka.models.Country;
import market.free.tochka.models.Store;
import market.free.tochka.stores.CatalogSyncStore;
import market.free.tochka.stores.CountrySyncStore;

import static market.free.tochka.tools.BottomMenuHelper.initBottomMenu;
import static market.free.tochka.tools.FileSystem.readIntConfig;
import static market.free.tochka.tools.FileSystem.readStringConfig;
import static market.free.tochka.tools.FileSystem.writeIntConfig;
import static market.free.tochka.tools.FileSystem.writeStringConfig;
import static market.free.tochka.tools.StoreItemHelper.getFavItemShop;
import static market.free.tochka.tools.StoreItemHelper.haveShopItemFavorite;
import static market.free.tochka.tools.Theming.applyTheme;
import static market.free.tochka.tools.Theming.isNightModeEnabled;
import static market.free.tochka.tools.UIHelper.checkSecuredActivity;
import static market.free.tochka.tools.UIHelper.setupDrawer;
import static market.free.tochka.tools.UIHelper.setupNonScreenShot;

/**
 * Basic activity for show search form.
 */
public class ActivitySearchForm extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {
    static RecyclerView rv;
    static List<Store> flist;
    Context cnt;
    String[] stringShippingTo;
    AppCompatAutoCompleteTextView textEditShipmentTo;
    LinearLayout loginformstart;
    RelativeLayout linlaHeaderProgress;
    Integer curCategory = 0;
    String curCategoryString;
    String serpDomestic;
    DrawerLayout drawer;
    RelativeLayout menuMainContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        cnt = getApplicationContext();

        setupNonScreenShot(this);

        setContentView(R.layout.activity_start_fast);

        ActivityStart.workData.setCurrentActivity(this.getClass().toString());

        drawer = findViewById(R.id.drawer_layout);
        menuMainContainer = findViewById(R.id.menuMainContainer);
        loginformstart = findViewById(R.id.loginformstart);
        linlaHeaderProgress = findViewById(R.id.linlaHeaderProgress);

        setupDrawer(getApplicationContext(), this);

        Button fastStartSerp = findViewById(R.id.fastStartSerp);
        fastStartSerp.setOnClickListener((View v) -> {
            writeIntConfig(cnt, ConfigKeys.currentSerpItem, 0);
            String to = textEditShipmentTo.getText().toString();
            if (to.length() == 0) to = ConfigKeys.worldwide;
            boolean check_find = false;
            if (stringShippingTo != null) {
                for (String s : stringShippingTo) {
                    int i = s.toLowerCase().indexOf(to.toLowerCase());
                    if (i >= 0) {
                        check_find = true;
                        break;
                    }
                }
            }
            if (!check_find) to = ConfigKeys.worldwide;
            to = to.substring(0, 1).toUpperCase() + to.substring(1).toLowerCase();
            writeStringConfig(cnt, ConfigKeys.filterShippingTo, textEditShipmentTo.getText().toString());
            //ActivityStart.workData.setFilterShippingTo(to);
            Intent intent = new Intent(getApplicationContext(), ActivitySerp.class);
            Bundle mBundle = new Bundle();
            mBundle.putString("type", "search");
            mBundle.putInt("curCategory", curCategory);
            mBundle.putString("serpDomestic", serpDomestic);
            mBundle.putString("curShippingTo", to);
            mBundle.putString("curShippingFrom", "");
            mBundle.putString("curSort", "");
            intent.putExtras(mBundle);
            startActivity(intent);
        });

        textEditShipmentTo = findViewById(R.id.textEditShipmentTo);
        String filterShippingTo = readStringConfig(cnt, ConfigKeys.filterShippingTo);
        if (filterShippingTo.length() > 0) {
            textEditShipmentTo.setText(filterShippingTo);
        }

        TextView fastcategory = findViewById(R.id.fastcategory);
        fastcategory.setOnClickListener((View v) -> startActivityForResult(new Intent(cnt, ActivityItemCategory.class), 1));

        String category = readStringConfig(getApplicationContext(), ConfigKeys.filterCategory);
        if (category.length() > 0) {
            curCategory = readIntConfig(cnt, ConfigKeys.filterCategoryId);
            fastcategory.setText(category.replace("+", ""));
        }

        String domesticStatus = readStringConfig(cnt, ConfigKeys.serpDomestic);
        Switch servDomestic = findViewById(R.id.servDomestic);
        if (domesticStatus.equals("1")) servDomestic.setChecked(true);
        servDomestic.setOnCheckedChangeListener((CompoundButton buttonView, boolean isChecked) -> {
            if (isChecked) {
                writeStringConfig(cnt, ConfigKeys.serpDomestic, "1");
                serpDomestic = "1";
            } else {
                writeStringConfig(cnt, ConfigKeys.serpDomestic, "0");
                serpDomestic = "0";
            }
        });

        //removeAllItemShop(context);
        if (haveShopItemFavorite(cnt)) {
            LinearLayout llTitle = findViewById(R.id.favHideTitle);
            llTitle.setVisibility(View.GONE);

            LinearLayout llRecycler = findViewById(R.id.favRecycler);
            llRecycler.setVisibility(View.VISIBLE);

            flist = new Vector<>();
            Collections.addAll(flist, getFavItemShop(cnt));

            rv = findViewById(R.id.favRecyclerView);
            int spacingInPixels = 15;
            rv.addItemDecoration(new SpacesItemDecorationHorizontalOnly(spacingInPixels));

            LinearLayoutManager layoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
            rv.setLayoutManager(layoutManager);

            FavRollAdapter fra = new FavRollAdapter(cnt, flist);

            rv.setItemAnimator(new DefaultItemAnimator());
            rv.setAdapter(fra);
        }

        initBottomMenu(this, getString(R.string.menu_search));

        drawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
        menuMainContainer.setVisibility(View.GONE);

        new NewVersionCheckAsync().execute();
        new RequestItemsAsyncTask().execute();

        overridePendingTransition(R.anim.fadeout, R.anim.fadein);

        applyTheme(this, null, cnt);

        if (isNightModeEnabled(cnt) && haveShopItemFavorite(cnt)) {
            rv.setBackgroundColor(getResources().getColor(R.color.night_grey));
        }
    }

    @Override
    public boolean onNavigationItemSelected(MenuItem item) {
        return true;
    }

    @Override
    public void onRestart() {
        super.onRestart();
        curCategory = readIntConfig(cnt, ConfigKeys.filterCategoryId);
        checkSecuredActivity(this);
    }

    @Override
    public void onBackPressed() {
        DrawerLayout drawer = findViewById(R.id.drawer_layout);
        if (drawer.isDrawerOpen(GravityCompat.START)) {
            drawer.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
            finish();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (resultCode == RESULT_OK) {
            try {
                curCategory = data.getExtras().getInt(ConfigKeys.filterCategoryId);
                curCategoryString = data.getExtras().getString(ConfigKeys.filterCategory).replace("+", "");
                writeIntConfig(cnt, ConfigKeys.filterCategoryId, curCategory);
                writeStringConfig(cnt, ConfigKeys.filterCategory, data.getExtras().getString(ConfigKeys.filterCategory));
                TextView tc = findViewById(R.id.fastcategory);
                tc.setText(curCategoryString);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Request all items from serp.
     */
    class RequestItemsAsyncTask extends AsyncTask<Void, Void, Boolean> {
        @Override
        protected Boolean doInBackground(Void... voids) {
            try {
                UserPersistentStorage.updateUserInfoAfterAuth(cnt);
                ActivityStart.workData.notification = ActivityStart.APIClient.listNotificationShort();
                CountrySyncStore.getInstance().getCountries();
                CatalogSyncStore.getInstance().getCategories();
                return true;
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        @Override
        protected void onPostExecute(Boolean items) {
            if (items) {
                try {
                    Country[] countries = CountrySyncStore.getInstance().getCountries();
                    stringShippingTo = new String[countries.length];
                    for (int i = 0; i < countries.length; i++) {
                        stringShippingTo[i] = countries[i].getName();
                    }
                    ArrayAdapter<String> adapterFilterShippingTo = new ArrayAdapter<>(cnt, android.R.layout.simple_spinner_item, stringShippingTo);
                    textEditShipmentTo.setAdapter(adapterFilterShippingTo);
                } catch (Exception e) {
                    e.printStackTrace();
                }

                linlaHeaderProgress.setVisibility(View.GONE);
                loginformstart.setVisibility(View.VISIBLE);
                drawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED);
                menuMainContainer.setVisibility(View.VISIBLE);
            } else {
                if (this.getClass().toString().split("\\$")[0].equals(ActivityStart.workData.getCurrentActivity())) {
                    startActivity(getIntent());
                    finishAffinity();
                }
            }
        }
    }

    /**
     * Get latest version apk from server json
     */
    private class NewVersionCheckAsync extends AsyncTask<Void, Void, Boolean> {

        @Override
        protected Boolean doInBackground(Void... params) {
            return ApplicationUpdate.appCanBeUpdated(getApplicationContext());
        }

        @Override
        protected void onPostExecute(Boolean result) {
            Button update = findViewById(R.id.fastStartUpdate);
            if (result) {
                update.setVisibility(View.VISIBLE);
            }
            update.setOnClickListener((View v) -> startActivity(new Intent(cnt, ActivityUpdate.class)));
        }

        @Override
        protected void onProgressUpdate(Void... values) {
        }
    }
}
