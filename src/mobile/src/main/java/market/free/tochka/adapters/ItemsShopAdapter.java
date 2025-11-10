package market.free.tochka.adapters;

import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.StrictMode;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.BindingAdapter;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import market.free.tochka.activity.ActivityStore;
import market.free.tochka.activity.ActivityStoreItem;
import market.free.tochka.config.ConfigKeys;
import market.free.tochka.databinding.ListShopItemGridBinding;
import market.free.tochka.helpers.ImageClassCur;
import market.free.tochka.models.Item;
import market.free.tochka.R;
import market.free.tochka.tools.Theming;
import market.free.tochka.stores.ItemImageSyncStore;
import market.free.tochka.stores.UserAvatarSyncStore;

import static market.free.tochka.tools.FileSystem.writeIntConfig;
import static market.free.tochka.tools.Theming.applyTheme;
import static market.free.tochka.tools.Images.addRoundedCorners;

/**
 * Items shop adapter.
 */
public class ItemsShopAdapter extends RecyclerView.Adapter<ItemsShopAdapter.MyViewHolder>  {

    private final List<Item> storeItems;
    Context cnt;
    AppCompatActivity act;

    /**
     * The type My view holder.
     */
    public static class MyViewHolder extends RecyclerView.ViewHolder {

        ListShopItemGridBinding binding;

        public MyViewHolder(ListShopItemGridBinding itemBinding) {
            super(itemBinding.getRoot());
            this.binding = itemBinding;
        }
    }

    /**
     * Instantiates a new Items shop adapter.
     *
     * @param cnt        the cnt
     * @param storeItems the store items
     */
    public ItemsShopAdapter(AppCompatActivity act, Context cnt,List<Item> storeItems) {
        this.storeItems = storeItems;
        this.cnt = cnt;
        this.act = act;
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent,
                                           int viewType) {
        ListShopItemGridBinding binding =
                DataBindingUtil.inflate(LayoutInflater.from(parent.getContext()), R.layout.list_shop_item_grid, parent, false);

        applyTheme(null, binding.getRoot(), cnt);

        return new MyViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(final MyViewHolder holder, final int listPosition) {
        Item sItem = storeItems.get(listPosition);
        String storeName = ((ActivityStore)act).store;
        sItem.setStorename(storeName);
        holder.binding.setItem(sItem);

        LinearLayout shopItemBackground = holder.binding.shopItemBackground;

        try {
            if (Theming.isNightModeEnabled(cnt)) {
                int pL = shopItemBackground.getPaddingLeft();
                int pT = shopItemBackground.getPaddingTop();
                int pR = shopItemBackground.getPaddingRight();
                int pB = shopItemBackground.getPaddingBottom();
                shopItemBackground.setBackgroundResource(R.drawable.layout_bg_start_login_reg_night);
                shopItemBackground.setPadding(pL, pT, pR, pB);
            }
        }catch (Exception ignored){

        }

        shopItemBackground.setOnClickListener((v)->{
            writeIntConfig(cnt, ConfigKeys.currentSerpItem,listPosition);
            Intent intentApp = new Intent(cnt, ActivityStoreItem.class);
            Bundle bundle = new Bundle();
            bundle.putString("id", storeName+sItem.getItemIdHash());
            bundle.putString("title", sItem.getName());
            bundle.putString("description", sItem.getDescription());
            bundle.putString("image", sItem.getItemImagePath());
            bundle.putString("rateShop", sItem.getStoreScore());
            bundle.putString("itemScore", sItem.getScore());
            intentApp.putExtras(bundle);
            intentApp.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            cnt.startActivity(intentApp);
        });

        holder.binding.itemStoreInfo.setOnClickListener((View v)->{
            Intent intent = new Intent(cnt, ActivityStore.class);
            Bundle bundle = new Bundle();
            bundle.putString("store_name",storeName);
            intent.putExtras(bundle);
            cnt.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return storeItems.size();
    }

    /**
     * Request image item from server async
     */
    private static class RequestImageAsync extends AsyncTask<ImageClassCur, Void, ImageClassCur> {

        @Override
        protected ImageClassCur doInBackground(ImageClassCur... params) {
            String path = params[0].curName;
            params[0].curBitmap = ItemImageSyncStore.getInstance().getImageItem(path);
            return params[0];
        }

        @Override
        protected void onPostExecute(final ImageClassCur result) {
            if(result.curBitmap!=null) {
                result.curImgView.setImageBitmap(addRoundedCorners(result.curBitmap, 5));
            }
        }

        @Override
        protected void onPreExecute() {}

        @Override
        protected void onProgressUpdate(Void... values) {}
    }

    /**
     * Request avatar from server async
     */
    private static class RequestAvatarAsync extends AsyncTask<ImageClassCur, Void, ImageClassCur> {

        @Override
        protected ImageClassCur doInBackground(ImageClassCur... params) {
            String user = params[0].curName;
            params[0].curBitmap = UserAvatarSyncStore.getInstance().getImageUserAvatar(user);
            return params[0];
        }

        @Override
        protected void onPostExecute(final ImageClassCur result) {
            result.curImgView.setImageBitmap(result.curBitmap);
        }

        @Override
        protected void onPreExecute() {}

        @Override
        protected void onProgressUpdate(Void... values) {}
    }

    @BindingAdapter("bind:imageItemUrl")
    public static void loadItemImage(ImageView imageView, String path) {
        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
        StrictMode.setThreadPolicy(policy);

        ImageClassCur ivd = new ImageClassCur();
        ivd.curImgView = imageView;
        ivd.curName = path;
        new RequestImageAsync().execute(ivd);
    }

    @BindingAdapter("bind:imageAvatarUrl")
    public static void loadAvatarImage(ImageView imageView, String path) {
        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
        StrictMode.setThreadPolicy(policy);

        ImageClassCur avd = new ImageClassCur();
        avd.curImgView = imageView;
        avd.curName = path;
        new RequestAvatarAsync().execute(avd);
    }
}