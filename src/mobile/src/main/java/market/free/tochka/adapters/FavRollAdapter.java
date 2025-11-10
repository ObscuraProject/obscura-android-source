package market.free.tochka.adapters;

import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.StrictMode;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.databinding.BindingAdapter;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import market.free.tochka.activity.ActivityStoreItem;
import market.free.tochka.databinding.ListFavItemsRollBinding;
import market.free.tochka.helpers.ImageClassCur;
import market.free.tochka.models.Store;
import market.free.tochka.R;
import market.free.tochka.stores.ItemImageSyncStore;

import static market.free.tochka.tools.StoreItemHelper.getFavItemShopString;
import static market.free.tochka.tools.Theming.applyTheme;
import static market.free.tochka.tools.Images.addRoundedCorners;

/**
 * Favorite items adapter
 */
public class FavRollAdapter extends RecyclerView.Adapter<FavRollAdapter.MyViewHolder> {

    private final List<Store> storeImages;
    Context cnt;

    /**
     * The type My view holder.
     */
    public static class MyViewHolder extends RecyclerView.ViewHolder {

        ListFavItemsRollBinding binding;

        public MyViewHolder(ListFavItemsRollBinding itemBinding) {
            super(itemBinding.getRoot());
            this.binding = itemBinding;
        }
    }

    /**
     * Instantiates a new Fav roll adapter.
     *
     * @param cnt          the cnt
     * @param storeImages the shop item favs
     */
    public FavRollAdapter(Context cnt, List<Store> storeImages) {
        this.storeImages = storeImages;
        this.cnt = cnt;
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent,
                                                        int viewType) {

        ListFavItemsRollBinding binding =
                DataBindingUtil.inflate(LayoutInflater.from(parent.getContext()), R.layout.list_fav_items_roll, parent, false);

        applyTheme(null, binding.getRoot(), cnt);

        return new MyViewHolder(binding);

    }

    @Override
    public void onBindViewHolder(final MyViewHolder holder, final int listPosition) {
        Store item = storeImages.get(listPosition);
        holder.binding.setItem(item);

        ImageView imageView = holder.binding.imgShopItem; //TODO fix store , not this type
        imageView.setOnClickListener((v)-> {
            Intent intentApp = new Intent(cnt, ActivityStoreItem.class);
            Bundle bundle = new Bundle();
            bundle.putBoolean("fav", true);
            bundle.putString("data", getFavItemShopString(cnt)[listPosition].getUuid());
            intentApp.putExtras(bundle);
            intentApp.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            cnt.startActivity(intentApp);
        });
    }

    @Override
    public int getItemCount() {
        return storeImages.size();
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
                result.curImgView.setImageBitmap(addRoundedCorners(result.curBitmap, 10));
            }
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

}
