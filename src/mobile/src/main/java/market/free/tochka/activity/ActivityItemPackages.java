package market.free.tochka.activity;

import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.RelativeLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.Collections;
import java.util.List;
import java.util.Vector;

import market.free.tochka.adapters.PackagesAdapter;
import market.free.tochka.R;
import market.free.tochka.helpers.SpacesItemDecoration;
import market.free.tochka.models.Item;
import market.free.tochka.models.ItemPackage;

import static market.free.tochka.tools.BottomMenuHelper.initBottomMenu;
import static market.free.tochka.tools.Theming.applyTheme;
import static market.free.tochka.tools.UIHelper.checkSecuredActivity;
import static market.free.tochka.tools.UIHelper.setupNonScreenShot;

/**
 * Activity list package items from element.
 */
public class ActivityItemPackages extends AppCompatActivity {

    public static View.OnClickListener myOnClickListener;
    static String uuid;
    static Context cnt;
    static List<ItemPackage> pitems;
    static RecyclerView listRecycle;
    RelativeLayout linlaHeaderProgress;
    FloatingActionButton fabEitItemPackage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        myOnClickListener = new MyOnClickListener(this);

        setupNonScreenShot(this);

        setContentView(R.layout.activity_item_packages);

        try {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        } catch (Exception e) {
            e.printStackTrace();
        }

        ActivityStart.workData.setCurrentActivity(this.getClass().toString());

        cnt = getApplicationContext();

        uuid = getIntent().getExtras().getString("uuid");

        linlaHeaderProgress = findViewById(R.id.linlaHeaderProgress);
        fabEitItemPackage = findViewById(R.id.fabEitItemPackage);

        fabEitItemPackage.setOnClickListener(v -> {
            Intent intentApp = new Intent(cnt, ActivityItemPackageEdit.class);
            Bundle bundle = new Bundle();
            bundle.putString("type", "new");
            bundle.putString("uuid", uuid);
            intentApp.putExtras(bundle);
            startActivity(intentApp);
        });

        listRecycle = findViewById(R.id.packagesRecycle);
        int spacingInPixels = 15;
        listRecycle.addItemDecoration(new SpacesItemDecoration(spacingInPixels));

        initBottomMenu(this, "");

        overridePendingTransition(R.anim.fadeout, R.anim.fadein);

        new RequestItemInfo().execute();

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

    @Override
    public void onBackPressed() {
        finish();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        checkSecuredActivity(this);
    }

    private static class MyOnClickListener implements View.OnClickListener {

        private final Context context;

        private MyOnClickListener(Context context) {
            this.context = context;
        }

        @Override
        public void onClick(View v) {
            int selectedItemPosition = listRecycle.getChildPosition(v);

            ItemPackage pkg = pitems.get(selectedItemPosition);

            Intent intentApp = new Intent(cnt, ActivityItemPackageEdit.class);
            Bundle bundle = new Bundle();
            bundle.putString("uuid", uuid);
            bundle.putString("title", pkg.getPackage_name());
            bundle.putString("price", pkg.getPrice_usd());
            bundle.putString("from", pkg.getCountry_shipping_from());
            bundle.putString("to", pkg.getCountry_shipping_to());
            bundle.putString("type", pkg.getHash());
            intentApp.putExtras(bundle);
            intentApp.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            cnt.startActivity(intentApp);
        }
    }

    /**
     * Request get packages list for shop item.
     */
    class RequestItemInfo extends AsyncTask<Void, Void, Item> {
        @Override
        protected Item doInBackground(Void... voids) {
            try {
                return ActivityStart.APIClient.item(ActivityStart.workData.getLogin(), uuid);
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        @Override
        protected void onPostExecute(Item items) {
            if (items != null) {
                pitems = new Vector<>();
                Collections.addAll(pitems, items.getPackages());
                PackagesAdapter newAdapter = new PackagesAdapter(cnt, pitems);
                linlaHeaderProgress.setVisibility(View.GONE);

                LinearLayoutManager layoutManager = new LinearLayoutManager(cnt);
                listRecycle.setLayoutManager(layoutManager);
                listRecycle.setItemAnimator(new DefaultItemAnimator());
                listRecycle.setVisibility(View.VISIBLE);
                listRecycle.setAdapter(newAdapter);
            } else {
                linlaHeaderProgress.setVisibility(View.GONE);
            }
        }
    }
}
