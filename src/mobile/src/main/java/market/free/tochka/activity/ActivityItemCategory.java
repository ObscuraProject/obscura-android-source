package market.free.tochka.activity;

import android.content.Context;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.tabs.TabLayout;

import market.free.tochka.fragmentadapters.FragmentCategoryAdapter;
import market.free.tochka.R;
import market.free.tochka.models.Category;
import market.free.tochka.stores.CatalogSyncStore;

import static market.free.tochka.tools.Theming.applyTheme;
import static market.free.tochka.tools.UIHelper.checkSecuredActivity;
import static market.free.tochka.tools.UIHelper.setupNonScreenShot;

/**
 * Activity for choosing item category
 */
public class ActivityItemCategory extends AppCompatActivity {
    Context context;
    Category[] categories;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setupNonScreenShot(this);

        context = getApplicationContext();

        ActivityStart.workData.setCurrentActivity(this.getClass().toString());

        setContentView(R.layout.activity_item_category);

        try {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        } catch (Exception e) {
            e.printStackTrace();
        }

        new RequestCategoryAsyncTask().execute();

        overridePendingTransition(R.anim.fadeout, R.anim.fadein);

        applyTheme(this, null, context);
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

    /**
     * Request categories from API
     */
    class RequestCategoryAsyncTask extends AsyncTask<Void, Void, String> {
        @Override
        protected String doInBackground(Void... voids) {
            try {
                categories = CatalogSyncStore.getInstance().getCategories();
            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
        }

        @Override
        protected void onPostExecute(String test) {
            ViewPager viewPager = findViewById(R.id.viewpager);
            viewPager.setAdapter(
                    new FragmentCategoryAdapter(getSupportFragmentManager(), context));
            viewPager.setOffscreenPageLimit(3);

            TabLayout tabLayout = findViewById(R.id.sliding_tabs);
            tabLayout.setupWithViewPager(viewPager);

            RelativeLayout rlHeaderProgress = findViewById(R.id.linlaHeaderProgress);
            LinearLayout categoriesGrid = findViewById(R.id.categoriesGrid);
            rlHeaderProgress.setVisibility(View.GONE);
            categoriesGrid.setVisibility(View.VISIBLE);
        }
    }
}
