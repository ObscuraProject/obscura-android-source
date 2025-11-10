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
import android.widget.RelativeLayout;

import androidx.databinding.BindingAdapter;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import market.free.tochka.activity.ActivityStore;
import market.free.tochka.databinding.ListStoresBinding;
import market.free.tochka.helpers.ImageClassCur;
import market.free.tochka.models.Store;
import market.free.tochka.R;
import market.free.tochka.tools.Theming;
import market.free.tochka.stores.ItemImageSyncStore;

import static market.free.tochka.tools.Theming.applyTheme;
import static market.free.tochka.tools.Images.addRoundedCorners;

/**
 * Shops adapter.
 */
public class StoresAdapter extends RecyclerView.Adapter<StoresAdapter.MyViewHolder> {

    private final List<Store> stores;
    Context cnt;

    /**
     * The type My view holder.
     */
    public static class MyViewHolder extends RecyclerView.ViewHolder {

        ListStoresBinding binding;

        public MyViewHolder(ListStoresBinding itemBinding) {
            super(itemBinding.getRoot());
            this.binding = itemBinding;
        }
    }

    /**
     * Instantiates a new Shops adapter.
     *
     * @param cnt    the cnt
     * @param stores the stores
     */
    public StoresAdapter(Context cnt, List<Store> stores) {
        this.stores = stores;
        this.cnt = cnt;
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent,
                                           int viewType) {
        ListStoresBinding binding =
                DataBindingUtil.inflate(LayoutInflater.from(parent.getContext()), R.layout.list_stores, parent, false);

        applyTheme(null, binding.getRoot(), cnt);

        return new MyViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(final MyViewHolder holder, final int listPosition) {
        Store store = stores.get(listPosition);
        holder.binding.setItem(store);

        RelativeLayout shopItemBackground = holder.binding.storesBackground;
        try {
            if (Theming.isNightModeEnabled(cnt)) {
                int pL = shopItemBackground.getPaddingLeft();
                int pT = shopItemBackground.getPaddingTop();
                int pR = shopItemBackground.getPaddingRight();
                int pB = shopItemBackground.getPaddingBottom();
                shopItemBackground.setBackgroundResource(R.drawable.layout_bg_start_login_reg_night);
                shopItemBackground.setPadding(pL, pT, pR, pB);
            }
        }catch (Exception e){
            e.printStackTrace();
        }

        shopItemBackground.setOnClickListener((View v) -> {
                Intent intent = new Intent(v.getContext(), ActivityStore.class);
                Bundle bundle = new Bundle();
                bundle.putString("store_name",store.getStorename());
                intent.putExtras(bundle);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                cnt.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return stores.size();
    }

    /**
     * Request shop image from server async.
     */
    private static class RequestAvatarAsync extends AsyncTask<ImageClassCur, Void, ImageClassCur> {

        @Override
        protected ImageClassCur doInBackground(ImageClassCur... params) {
            String path = "/user-avatar/"+params[0].curName;
            params[0].curBitmap = ItemImageSyncStore.getInstance().getImageItem(path);
            return params[0];
        }

        @Override
        protected void onPostExecute(final ImageClassCur result) {
            try {
                result.curImgView.setImageBitmap(addRoundedCorners(result.curBitmap, 5));
            }catch (Exception e){
                e.printStackTrace();
            }
        }

        @Override
        protected void onPreExecute() {}

        @Override
        protected void onProgressUpdate(Void... values) {}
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