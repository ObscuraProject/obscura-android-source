package market.free.tochka.activity;

import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatSpinner;
import androidx.arch.core.util.Function;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;

import java.util.List;
import java.util.Vector;

import market.free.tochka.adapters.RatesAdapter;
import market.free.tochka.config.Config;
import market.free.tochka.R;
import market.free.tochka.helpers.ImageClassCur;
import market.free.tochka.helpers.SpacesItemDecoration;
import market.free.tochka.models.Item;
import market.free.tochka.models.ItemPackage;
import market.free.tochka.models.RatingReview;
import market.free.tochka.models.Store;
import market.free.tochka.models.StoreResponse;
import market.free.tochka.stores.ItemImageSyncStore;
import market.free.tochka.stores.ItemStore;
import market.free.tochka.stores.StoreDetailsStore;
import market.free.tochka.stores.UserAvatarSyncStore;

import static market.free.tochka.tools.BottomMenuHelper.initBottomMenu;
import static market.free.tochka.tools.Debug.log;
import static market.free.tochka.tools.FileSystem.readStringConfig;
import static market.free.tochka.tools.FileSystem.writeIntConfig;
import static market.free.tochka.tools.FileSystem.writeStringConfig;
import static market.free.tochka.tools.Images.addRoundedCorners;
import static market.free.tochka.tools.StoreItemHelper.addFavItemShop;
import static market.free.tochka.tools.StoreItemHelper.reallyFavoriteItemShop;
import static market.free.tochka.tools.StoreItemHelper.removeFavItemShop;
import static market.free.tochka.tools.Theming.applyTheme;
import static market.free.tochka.tools.UIHelper.checkSecuredActivity;
import static market.free.tochka.tools.UIHelper.setupNonScreenShot;

/**
 * Activity showing current item from shop
 */
public class ActivityStoreItem extends AppCompatActivity {
    TextView txtTitle,
            txtShopName, txtCurrentCalculdatedPrice, txtDescription, itemShopPriceFrom, titleUserReviews;
    ImageView imageView, imgShopAvatar;
    AppCompatSpinner dynamicSpinner, spinerShip;
    Button buy;
    LinearLayout vendorReviewsShade;
    RelativeLayout shipmentDF, packegeDF;
    FloatingActionButton fabEitItemVendor;
    String[] hashes;
    String itemHash = "", vendorNick = "", itemId = "", Curhash = "";
    Integer price1 = 0, price2 = 0;
    Boolean checkMail = false, checkPackage = false;
    Store vendoritem = null;
    Item prodItem = null;
    Bundle bundle;
    Context cnt;
    String storePGP;
    RelativeLayout loader;
    LinearLayout content;
    RecyclerView listRecycle;
    TextView itemSelectedPackage, itemSelectedShipping;
    String favdata = "";
    String title;

    Boolean processed = false;
    Function<Item, Void> onUpdateItemDatabase = input -> {
        prodItem = input;
        if (prodItem != null && vendoritem != null && !processed) {
            processData();
        }
        return null;
    };
    Function<StoreResponse, Void> onUpdateShopDatabase = input -> {
        vendoritem = input.getStore();
        if (prodItem != null && vendoritem != null && !processed) {
            processData();
        }
        return null;
    };
    Function<Exception, Void> onErrorException = new Function<Exception, Void>() {
        @Override
        public Void apply(Exception input) {
            input.printStackTrace();
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    loader.setVisibility(View.GONE);
                    listRecycle.setVisibility(View.GONE);
                    titleUserReviews.setVisibility(View.GONE);
                    vendorReviewsShade.setVisibility(View.GONE);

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

        setupNonScreenShot(this);

        setContentView(R.layout.activity_store_item);

        //getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        ActivityStart.workData.setCurrentActivity(this.getClass().toString());

        cnt = getApplicationContext();

        processed = false;

        loader = findViewById(R.id.linlaHeaderProgress);
        content = findViewById(R.id.vendorContextLinearLayout);
        itemSelectedPackage = findViewById(R.id.itemSelectedPackage);
        itemSelectedShipping = findViewById(R.id.itemSelectedShipping);
        titleUserReviews = findViewById(R.id.vendorTextTitleUserReviews);
        listRecycle = findViewById(R.id.storeRateRecycle);
        txtDescription = findViewById(R.id.itemShopDescription);
        itemShopPriceFrom = findViewById(R.id.itemShopPriceFrom);
        imageView = findViewById(R.id.imgShopItem);
        txtTitle = findViewById(R.id.itemShopText);
        txtShopName = findViewById(R.id.itemShopName);
        imgShopAvatar = findViewById(R.id.imgShopAvatar);
        txtCurrentCalculdatedPrice = findViewById(R.id.currentCalculdatedPrice);
        buy = findViewById(R.id.vendoritembuy);
        spinerShip = findViewById(R.id.spinnerVarShip);
        dynamicSpinner = findViewById(R.id.spinnerVarBuy);
        shipmentDF = findViewById(R.id.spinnerDefaultShipment);
        packegeDF = findViewById(R.id.spinnerDefaultPackage);
        TextView rateShop = findViewById(R.id.itemShopRate);
        RatingBar ratebar = findViewById(R.id.ratingBarShop);
        fabEitItemVendor = findViewById(R.id.fabEitItemVendor);

        bundle = getIntent().getExtras();

        if (bundle.getBoolean("fav", false)) {
            String s = bundle.getString("data");
            bundle.putString("vendorNick", s.split(":::")[0]);
            bundle.putString("itemId", s.split(":::")[1]);
            bundle.putString("image", s.split(":::")[2]);
            bundle.putString("title", s.split(":::")[3]);
            bundle.putString("itemScore", s.split(":::")[4]);
            bundle.putString("rateShop", s.split(":::")[5]);
            bundle.putString("id", s.split(":::")[0] + ":::" + s.split(":::")[1]);
        }

        itemHash = bundle.getString("id");
        vendorNick = itemHash.split(":::")[0];
        itemId = itemHash.split(":::")[1];
        title = bundle.getString("title");
        setTitle(title);

        favdata = vendorNick + ":::" + itemId + ":::" + bundle.getString("image") + ":::" + bundle.getString("title") + ":::" + bundle.getString("itemScore") + ":::" + bundle.getString("rateShop");

        ImageView addtofav = findViewById(R.id.addtofav);
        if (reallyFavoriteItemShop(cnt, itemId)) {
            addtofav.setImageDrawable(getResources().getDrawable(R.drawable.ic_star_black_24dp));
        }
        addtofav.setOnClickListener(v -> {
            if (reallyFavoriteItemShop(cnt, itemId)) {
                removeFavItemShop(cnt, itemId);
                addtofav.setImageDrawable(getResources().getDrawable(R.drawable.ic_star_border_black_24dp));
            } else {
                addFavItemShop(cnt, favdata);
                addtofav.setImageDrawable(getResources().getDrawable(R.drawable.ic_star_black_24dp));
            }
        });

        writeStringConfig(cnt, "cur_payment_image", bundle.getString("image"));

        if (vendorNick.equals(ActivityStart.workData.getLogin())) {
            fabEitItemVendor.setVisibility(View.VISIBLE);
        }
        fabEitItemVendor.setOnClickListener(v -> {
            Intent intentApp = new Intent(cnt, ActivityStoreItemEdit.class);
            Bundle bundle = new Bundle();
            bundle.putString("type", "edit");
            bundle.putString("uuid", itemId);
            intentApp.putExtras(bundle);
            startActivity(intentApp);
        });

        String s = bundle.getString("itemScore", "0");
        float f = Float.parseFloat(s);
        ratebar.setRating(f);
        writeStringConfig(cnt, "cur_payment_rate_item", bundle.getString("itemScore"));

        txtShopName.setText("@" + vendorNick);

        imgShopAvatar.setOnClickListener((View v) -> {
            Intent intent = new Intent(cnt, ActivityStore.class);
            Bundle bundle = new Bundle();
            bundle.putString("store_name", vendorNick);
            intent.putExtras(bundle);
            startActivity(intent);
        });

        s = bundle.getString("rateShop");
        rateShop.setText(s);//+"/1000+"
        writeStringConfig(cnt, "cur_payment_rate_shop", bundle.getString("rateShop"));

        buy.setOnClickListener(view -> vendorBuyButton());
        buy.setActivated(false);

        spinerShip.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view,
                                       int position, long id) {
                vendorSpinnerShip(parent, position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        dynamicSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view,
                                       int position, long id) {
                vendorSpinnerPackage(parent, position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        shipmentDF.setOnClickListener(v -> {
            spinerShip.performClick();
            checkMail = true;
        });

        packegeDF.setOnClickListener(v -> {
            dynamicSpinner.performClick();
            checkPackage = true;
        });

        LinearLayout storeInfo = findViewById(R.id.itemStoreInfo);
        storeInfo.setOnClickListener((View v) -> {
            Intent intent = new Intent(cnt, ActivityStore.class);
            Bundle bundle = new Bundle();
            bundle.putString("store_name", vendorNick);
            intent.putExtras(bundle);
            startActivity(intent);
        });

        initBottomMenu(this, getString(R.string.menu_search));

        overridePendingTransition(R.anim.fadeout, R.anim.fadein);

        new RequestItemInfo().execute("");
        ItemStore.getInstance().subscribe(onUpdateItemDatabase, onErrorException);
        ItemStore.getInstance().performRequest(vendorNick, itemId);

        StoreDetailsStore.getInstance().subscribe(onUpdateShopDatabase, onErrorException);
        StoreDetailsStore.getInstance().performRequest(vendorNick);

        applyTheme(this, null, cnt);
    }

    private void vendorBuyButton() {
        if (checkMail && checkPackage) {
            Bundle bundle = new Bundle();

            Intent intentApp = new Intent(cnt, ActivityPurchase.class);
            bundle.putString("title", title);
            bundle.putString("hash", readStringConfig(cnt, "currentHashItem"));
            bundle.putString("id", itemId);
            bundle.putString("username", vendorNick);
            bundle.putString("hash", Curhash);
            bundle.putString("title", bundle.getString("title"));
            bundle.putString("desc", bundle.getString("description"));
            bundle.putString("pgp", storePGP);
            bundle.putString("cur_pay", String.valueOf(price1 + price2));
            intentApp.putExtras(bundle);

            //writeStringConfig(cnt,"cur_pay",String.valueOf(price1+price2));

            startActivity(intentApp);
        } else {
            Toast.makeText(cnt, getString(R.string.serp_item_need_select_package_delivery), Toast.LENGTH_LONG).show();
        }
    }

    private void vendorSpinnerShip(AdapterView<?> parent, int position) {
        writeStringConfig(cnt, "cur_payment_shiptype", (String) parent.getItemAtPosition(+position));
        checkMail = true;
        try {
            JSONArray jso = new JSONArray(vendoritem.getShipping_options().toString());
            price1 = jso.getJSONObject(position).getInt("price_usd");
            writeStringConfig(cnt, "cur_payment_shiptype_id", jso.getJSONObject(position).getString("ID"));

            itemSelectedShipping.setText((String) parent.getItemAtPosition(+position)); // TODO fix bug with 1 elements
        } catch (Exception e) {
            price1 = 0;
            itemSelectedShipping.setText((String) parent.getItemAtPosition(+position));
            writeStringConfig(cnt, "cur_payment_shiptype_id", "1");
        }
        txtCurrentCalculdatedPrice.setText((price1 + price2) + "$");
    }

    private void vendorSpinnerPackage(AdapterView<?> parent, int position) {
        checkPackage = true;
        try {
            //JSONArray ja = new JSONArray(prodItem.getPackages().toString());
            ItemPackage[] pa = prodItem.getPackages();
            //log(ja.toString());
            writeStringConfig(getApplicationContext(), "currentHashItem", pa[position].getHash());//ja.getJSONObject(position).getString("hash")
            price2 = Integer.parseInt(pa[position].getPrice_usd());
            txtCurrentCalculdatedPrice.setText((price1 + price2) + "$");
            log(pa[position].getPrice_usd() + "$");//ja.getJSONObject(position).getInt("price_usd")
            writeIntConfig(cnt, "cur_payment_price", price2);//ja.getJSONObject(position).getInt("price_usd")

            itemSelectedPackage.setText((String) parent.getItemAtPosition(+position));
        } catch (Exception e) {
            e.printStackTrace();
        }
        Curhash = hashes[position];
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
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

    private void processData() {

        if (prodItem != null && vendoritem != null) {
            if (!processed) {
                processed = true;

                buy.setActivated(true);

                storePGP = vendoritem.getPgp();

                ItemPackage[] pa = prodItem.getPackages();
                if (pa != null && pa.length > 0) {
                    txtCurrentCalculdatedPrice.setText(Integer.parseInt(pa[0].getPrice_usd()) + "$");
                } else {
                    checkPackage = false;
                }

                txtDescription.setText(prodItem.getDescription());
                if (pa != null && pa.length > 0) {
                    String[] items = new String[pa.length];
                    hashes = new String[pa.length];
                    for (int i = 0; i < pa.length; i++) {
                        items[i] = pa[i].getPackage_name() + " (" + pa[i].getPrice_usd() + "$" + ")";
                        hashes[i] = pa[i].getHash();
                        if (i == 0) {
                            itemShopPriceFrom.setText("from " + pa[i].getPrice_usd() + "$");
                        }
                    }

                    if (pa.length == 1) {
                        checkPackage = true;
                    }

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(cnt, android.R.layout.simple_spinner_item, items);
                    dynamicSpinner.setAdapter(adapter);
                }

                try {
                    JSONArray jso = new JSONArray(vendoritem.getShipping_options().toString());
                    String[] items = new String[jso.length()];
                    for (int i = 0; i < jso.length(); i++) {
                        items[i] = jso.getJSONObject(i).getString("name") + "(" + jso.getJSONObject(i).getString("price_usd") + " USD)";
                    }
                    if (jso.length() == 0) {
                        items = new String[1];
                        items[0] = getString(R.string.serp_item_free_shipping);
                        //st.add("free shipping");
                        checkMail = true;
                        writeStringConfig(cnt, "cur_payment_shiptype", getString(R.string.serp_item_free_shipping));
                        writeStringConfig(cnt, "cur_payment_shiptype_id", "1"); // TODO check id
                    }
                    ArrayAdapter<String> shipadapter = new ArrayAdapter<>(cnt, android.R.layout.simple_spinner_item, items);
                    spinerShip.setAdapter(shipadapter);
                } catch (Exception e) {
                    e.printStackTrace();
                }

                if (prodItem.getRating_reviews() != null) {
                    RatingReview[] ritems = prodItem.getRating_reviews();

                    List<RatingReview> fritems = new Vector<>();
                    int j = 0;
                    for (RatingReview i : ritems) {
                        fritems.add(i);
                        if (j == 9) break;
                        j++;
                    }

                    int spacingInPixels = 5;
                    listRecycle.addItemDecoration(new SpacesItemDecoration(spacingInPixels));
                    RatesAdapter adapter = new RatesAdapter(cnt, fritems);
                    RecyclerView.LayoutManager mLayoutManager = new LinearLayoutManager(cnt);
                    listRecycle.setLayoutManager(mLayoutManager);
                    listRecycle.setItemAnimator(new DefaultItemAnimator());
                    listRecycle.setAdapter(adapter);
                } else {
                    listRecycle.setVisibility(View.GONE);
                    titleUserReviews.setVisibility(View.GONE);
                    vendorReviewsShade.setVisibility(View.GONE);

                }
                loader.setVisibility(View.GONE);
                content.setVisibility(View.VISIBLE);
            }

        }
    }

    /**
     * Request all data items async.
     */
    private class RequestItemInfo extends AsyncTask<String, Void, Item> {
        @Override
        protected Item doInBackground(String... params) {
            ImageClassCur cur_img = new ImageClassCur(bundle.getString("image"));
            cur_img.curBitmap = ItemImageSyncStore.getInstance().getImageItem(cur_img.curName);
            if (cur_img != null && cur_img.curBitmap != null) {
                imageView.setImageBitmap(addRoundedCorners(cur_img.curBitmap, 5));
            }

            ImageClassCur cur_shop_img = new ImageClassCur();
            cur_shop_img.curBitmap = UserAvatarSyncStore.getInstance().getImageUserAvatar(vendorNick);
            if (cur_shop_img.curBitmap != null) {
                imgShopAvatar.setImageBitmap(cur_shop_img.curBitmap);
            }

            return null;
        }

        @Override
        protected void onPreExecute() {

        }

        @Override
        protected void onPostExecute(Item result) {

        }

        @Override
        protected void onProgressUpdate(Void... values) {
        }
    }
}
