package market.free.tochka.activity;

import android.content.Context;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.arch.core.util.Function;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.navigation.NavigationView;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

import market.free.tochka.adapters.SerpAdapter;
import market.free.tochka.config.ConfigKeys;
import market.free.tochka.R;
import market.free.tochka.helpers.SpacesItemDecoration;
import market.free.tochka.models.SERPItemStoreCollection;
import market.free.tochka.models.SERPItems;
import market.free.tochka.models.SERPQuery;
import market.free.tochka.stores.SERPItemStore;

import static market.free.tochka.tools.BottomMenuHelper.initBottomMenu;
import static market.free.tochka.tools.FileSystem.writeIntConfig;
import static market.free.tochka.tools.Theming.applyTheme;
import static market.free.tochka.tools.UIHelper.checkSecuredActivity;
import static market.free.tochka.tools.UIHelper.isTablet;
import static market.free.tochka.tools.UIHelper.setupDrawer;
import static market.free.tochka.tools.UIHelper.setupNonScreenShot;

/**
 * Activity showing all elements from all shops (SERP)
 */
public class ActivitySerp extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener, SwipeRefreshLayout.OnRefreshListener {

    private static List<SERPItems> sitems;
    private static RecyclerView listRecycle;
    private static Context cnt;
    RelativeLayout rlHeaderProgress;
    Integer curPage;
    Integer pages;
    Integer countPerPage;
    Integer toCurPage;
    View parentLayout;
    String type = "search";
    String title;
    String curSort;
    String curShippingFrom;
    String curShippingTo;
    Integer curCategory;
    String serpDomestic;
    SERPQuery serpQuery;
    boolean needScroll = false;
    Function<SERPItemStoreCollection, Void> onUpdateDatabase = input -> {

        if (input == null) {
            rlHeaderProgress.setVisibility(View.GONE);
            listRecycle.setVisibility(View.VISIBLE);
            return null;
        }

        pages = input.getNumberOfPages();
        if (needScroll) {
            curPage = input.getPagesFetched();
        } else {
            curPage = 1;
        }

        setTitle(title + " (" + curPage + "/" + pages + ")");

        SerpAdapter newAdapter = new SerpAdapter(cnt, input.getItems());
        rlHeaderProgress.setVisibility(View.GONE);

        if (!isTablet(cnt)) {
            RecyclerView.LayoutManager mLayoutManager = new LinearLayoutManager(cnt);
            listRecycle.setLayoutManager(mLayoutManager);
        } else {
            RecyclerView.LayoutManager mLayoutManager = new GridLayoutManager(cnt, 2);
            listRecycle.setLayoutManager(mLayoutManager);
        }

        listRecycle.setItemAnimator(new DefaultItemAnimator());
        listRecycle.setVisibility(View.VISIBLE);
        listRecycle.setAdapter(newAdapter);

        if (curPage == 1) {
            listRecycle.scrollToPosition(0);
            countPerPage = input.getItems().size() / input.getPagesFetched();
        } else {
            if (needScroll)
                listRecycle.scrollToPosition((curPage - 1) * countPerPage + 1);
        }

        needScroll = true;

        return null;
    };
    Function<Exception, Void> onErrorException = new Function<Exception, Void>() {
        @Override
        public Void apply(Exception input) {
            input.printStackTrace();
            runOnUiThread(() -> rlHeaderProgress.setVisibility(View.GONE)
            );
            return null;
        }
    };
    private SwipeRefreshLayout mSwipeRefreshLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setupNonScreenShot(this);

        curPage = 1;
        pages = 1;
        countPerPage = 0;

        toCurPage = 1;

        setContentView(R.layout.activity_serp);

        ActivityStart.workData.setCurrentActivity(this.getClass().toString());

        cnt = getApplicationContext();

        if (getIntent().getExtras() == null) {
            finish();
            return;
        }

        if (getIntent().getExtras().getString("type") != null) {
            type = getIntent().getExtras().getString("type", "search");
            curCategory = getIntent().getExtras().getInt("curCategory", 1);
            curSort = getIntent().getExtras().getString("curSort", "");
            curShippingFrom = getIntent().getExtras().getString("curShippingFrom", "");
            curShippingTo = getIntent().getExtras().getString("curShippingTo", "");
            serpDomestic = getIntent().getExtras().getString("serpDomestic", "0");
        }

        serpQuery = new SERPQuery(curSort, curShippingFrom, curShippingTo, curCategory, Boolean.getBoolean(serpDomestic));
        SERPItemStore.getInstance().subscribe(serpQuery, onUpdateDatabase, onErrorException);

        mSwipeRefreshLayout = findViewById(R.id.swiperefresh);
        mSwipeRefreshLayout.setVisibility(View.VISIBLE);
        mSwipeRefreshLayout.setOnRefreshListener(this);

        parentLayout = findViewById(android.R.id.content);

        listRecycle = findViewById(R.id.serpRecycleView);
        int spacingInPixels = 15;
        listRecycle.addItemDecoration(new SpacesItemDecoration(spacingInPixels));
        listRecycle.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);

                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                int visibleItemCount = layoutManager.getChildCount();
                int totalItemCount = layoutManager.getItemCount();
                int pastVisibleItems = layoutManager.findFirstCompletelyVisibleItemPosition();

                if (pastVisibleItems + visibleItemCount >= totalItemCount) {
                    if (curPage < pages) {
                        listRecycle.setVisibility(View.GONE);
                        rlHeaderProgress.setVisibility(View.VISIBLE);
                        SERPItemStore.getInstance().performRequest(serpQuery, curPage);
                    }
                }
            }
        });

        setupDrawer(cnt, this);

        rlHeaderProgress = findViewById(R.id.linlaHeaderProgress);
        rlHeaderProgress.setVisibility(View.VISIBLE);

        switch (type) {
            case "search":
                title = getString(R.string.title_activity_main);
                initBottomMenu(this, getString(R.string.menu_search));
                break;
            case "deals":
                writeIntConfig(cnt, ConfigKeys.currentSerpItem, 0);
                pages = 1;
                title = getString(R.string.title_activity_main_deals);
                initBottomMenu(this, getString(R.string.menu_deals));
                break;
        }
        setTitle(title);

        SERPItemStore.getInstance().performRequest(serpQuery, 0);

        overridePendingTransition(R.anim.fadeout, R.anim.fadein);

        applyTheme(this, null, cnt);
    }

    @Override
    public void onRefresh() {
        Snackbar.make(parentLayout, getString(R.string.serp_update_starting), Snackbar.LENGTH_LONG).show();

        curPage = 1;
        mSwipeRefreshLayout.setRefreshing(false);
        listRecycle.setVisibility(View.GONE);
        rlHeaderProgress.setVisibility(View.VISIBLE);


        SERPQuery serpQuery = new SERPQuery(curSort, curShippingFrom, curShippingTo, curCategory, Boolean.getBoolean(serpDomestic));
        SERPItemStore.getInstance().reset(serpQuery);
        SERPItemStore.getInstance().performRequest(serpQuery, 0);
    }

    @Override
    public void onBackPressed() {
        DrawerLayout drawer = findViewById(R.id.drawer_layout);
        if (drawer.isDrawerOpen(GravityCompat.START)) {
            drawer.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        return super.onOptionsItemSelected(item);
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

    @Override
    public void onDestroy() {
        super.onDestroy();
        SERPItemStore.getInstance().unsubscribe(serpQuery);
    }
}
