package market.free.tochka.activity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.arch.core.util.Function;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import market.free.tochka.adapters.StoresAdapter;
import market.free.tochka.config.Config;
import market.free.tochka.R;
import market.free.tochka.helpers.SpacesItemDecoration;
import market.free.tochka.models.Store;
import market.free.tochka.models.StoreListStoreCollection;
import market.free.tochka.stores.SERPStoreStore;

import static market.free.tochka.tools.BottomMenuHelper.initBottomMenu;
import static market.free.tochka.tools.Theming.applyTheme;
import static market.free.tochka.tools.UIHelper.checkSecuredActivity;
import static market.free.tochka.tools.UIHelper.isTablet;
import static market.free.tochka.tools.UIHelper.setupDrawer;
import static market.free.tochka.tools.UIHelper.setupNonScreenShot;


/**
 * Activity showing list stores in market.
 */
public class ActivityStores extends AppCompatActivity {

    static List<Store> pitems;
    private static RecyclerView listRecycle;
    public Context cnt;
    Integer curPage;
    Integer pages;
    Integer countPerPage;
    Integer toCurPage;
    RelativeLayout linlaHeaderProgress;
    boolean needScroll = false;
    Function<StoreListStoreCollection, Void> onUpdateDatabase = input -> {

        if (input == null) {
            linlaHeaderProgress.setVisibility(View.GONE);
            listRecycle.setVisibility(View.VISIBLE);
            return null;
        }

        curPage = input.page;
        pages = input.pages;
        pitems = input.items;

        setTitle(getString(R.string.stores_title) + " (" + curPage + "/" + pages + ")");

        StoresAdapter newAdapter = new StoresAdapter(cnt, pitems);
        linlaHeaderProgress.setVisibility(View.GONE);

        if (!isTablet(cnt)) {
            RecyclerView.LayoutManager mLayoutManager = new GridLayoutManager(cnt, 2);
            listRecycle.setLayoutManager(mLayoutManager);
        } else {
            RecyclerView.LayoutManager mLayoutManager = new GridLayoutManager(cnt, 4);
            listRecycle.setLayoutManager(mLayoutManager);
        }

        listRecycle.setItemAnimator(new DefaultItemAnimator());
        listRecycle.setVisibility(View.VISIBLE);
        listRecycle.setAdapter(newAdapter);

        if (curPage == 1) {
            countPerPage = pitems.size();
        } else {
            if (!curPage.equals(pages)) {
                listRecycle.scrollToPosition((curPage - 1) * countPerPage + 1);
                //list.setSelection((curPage-1)*countPerPage+1);
            } else {
                if (pages != 1) {
                    if (needScroll)
                        listRecycle.scrollToPosition((curPage - 1) * countPerPage + 1);
                    //list.setSelection((curPage-1)*countPerPage+1);
                }
            }
        }

        needScroll = true;

        return null;
    };
    Function<Exception, Void> onErrorException = new Function<Exception, Void>() {
        @Override
        public Void apply(Exception input) {
            input.printStackTrace();
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    linlaHeaderProgress.setVisibility(View.GONE);

                    if (Config.needRetryForError)
                        if (this.getClass().toString().split("\\$")[0].equals(ActivityStart.workData.getCurrentActivity())) {
                            Intent intentApp = new Intent(getApplicationContext(), ActivityStores.class);
                            startActivity(intentApp);
                            finish();
                        }
                }
            });
            return null;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        curPage = 1;
        pages = 1;
        countPerPage = 0;

        toCurPage = 1;

        setupNonScreenShot(this);

        setContentView(R.layout.activity_stores);

        ActivityStart.workData.setCurrentActivity(this.getClass().toString());

        cnt = getApplicationContext();

        setupDrawer(getApplicationContext(), this);

        linlaHeaderProgress = findViewById(R.id.linlaHeaderProgress);

        listRecycle = findViewById(R.id.storesRecycleView);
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
                    if (curPage <= pages) {
                        //curPage++;
                        //setTitle(getString(R.string.stores_title) + " (" + curPage + "/" + pages + ")");

                        listRecycle.setVisibility(View.GONE);
                        linlaHeaderProgress.setVisibility(View.VISIBLE);

                        //new RequestStoresItemsAsync().execute(curPage);
                        SERPStoreStore.getInstance().performRequest(curPage + 1);
                    }
                }
            }
        });

        initBottomMenu(this, getString(R.string.menu_stores));

        overridePendingTransition(R.anim.fadeout, R.anim.fadein);

        //new RequestStoresItemsAsync().execute(curPage);
        SERPStoreStore.getInstance().subscribe(onUpdateDatabase, onErrorException);
        SERPStoreStore.getInstance().performRequest(1);

        applyTheme(this, null, cnt);
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        checkSecuredActivity(this);
    }

}
