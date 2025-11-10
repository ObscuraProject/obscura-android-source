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

import androidx.databinding.BindingAdapter;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import market.free.tochka.activity.ActivityStore;
import market.free.tochka.activity.ActivityStoreItem;
import market.free.tochka.tools.Theming;
import market.free.tochka.helpers.ImageClassCur;
import market.free.tochka.models.SERPItems;
import market.free.tochka.R;
import market.free.tochka.databinding.ListShopItemBinding;
import market.free.tochka.stores.ItemImageSyncStore;
import market.free.tochka.stores.UserAvatarSyncStore;

import static market.free.tochka.tools.Images.addRoundedCorners;
import static market.free.tochka.tools.Theming.applyTheme;

/**
 * Serp adapter. (Items list)
 */
public class SerpAdapter extends RecyclerView.Adapter<SerpAdapter.SERPItemsViewHolder> {

    private final List<SERPItems> serpItems;
    private Context cnt;

    public class SERPItemsViewHolder extends RecyclerView.ViewHolder {

        ListShopItemBinding binding;

        public SERPItemsViewHolder(ListShopItemBinding itemBinding) {
            super(itemBinding.getRoot());
            this.binding = itemBinding;
        }
    }

    /**
     * Instantiates a new Serp adapter.
     *
     * @param serpItems the serp items
     */
    public SerpAdapter(Context cnt, List<SERPItems> serpItems) {
        this.serpItems = serpItems;
        this.cnt = cnt;
    }

    @Override
    public SERPItemsViewHolder onCreateViewHolder(ViewGroup parent,
                                                        int viewType) {
        ListShopItemBinding binding =
                DataBindingUtil.inflate(LayoutInflater.from(parent.getContext()), R.layout.list_shop_item, parent, false);

        applyTheme(null, binding.getRoot(), cnt);

        return new SERPItemsViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(SERPItemsViewHolder holder, int position) {
        SERPItems serp = serpItems.get(position);
        holder.binding.setItem(serp);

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
        } catch (Exception ignored) {

        }

        holder.binding.shopItemBackground.setOnClickListener(v -> {
            SERPItems item = serpItems.get(position);

            Intent intentApp = new Intent(cnt, ActivityStoreItem.class);
            Bundle bundle = new Bundle();
            bundle.putString("id", item.getItemIdHash());
            bundle.putString("title", item.getItemName());
            bundle.putString("description", item.getItemDescription());
            bundle.putString("image", item.getItemImagePath());
            bundle.putString("rateShop", item.getStoreScore());
            bundle.putString("itemScore", item.getItemScore());
            intentApp.putExtras(bundle);
            intentApp.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            cnt.startActivity(intentApp);
        });

        holder.binding.itemStoreInfo.setOnClickListener((View v)->{
            Intent intent = new Intent(cnt, ActivityStore.class);
            Bundle bundle = new Bundle();
            bundle.putString("store_name",serp.getStorename());
            intent.putExtras(bundle);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            cnt.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return serpItems.size();
    }

    /**
     * Request image item from server async.
     */
    private static class RequestImageItemAsync extends AsyncTask<ImageClassCur, Void, ImageClassCur> {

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
     * Request avatar from server async.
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
        new RequestImageItemAsync().execute(ivd);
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
