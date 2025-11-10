package market.free.tochka.adapters;

import android.content.Context;
import android.os.AsyncTask;
import android.os.StrictMode;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.databinding.BindingAdapter;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import market.free.tochka.databinding.ListReviewsItemBinding;
import market.free.tochka.helpers.ImageClassCur;
import market.free.tochka.models.RatingReview;
import market.free.tochka.R;
import market.free.tochka.tools.Theming;
import market.free.tochka.stores.UserAvatarSyncStore;

import static market.free.tochka.tools.UIHelper.findViews;

/**
 * Rates adapter.
 */
public class RatesAdapter extends RecyclerView.Adapter<RatesAdapter.MyViewHolder>  {

    private final List<RatingReview> ratingReviews;
    Context cnt;

    /**
     * The type My view holder.
     */
    public static class MyViewHolder extends RecyclerView.ViewHolder {
        ListReviewsItemBinding binding;

        public MyViewHolder(ListReviewsItemBinding itemBinding) {
            super(itemBinding.getRoot());
            this.binding = itemBinding;
        }
    }

    /**
     * Instantiates a new Rates adapter.
     *
     * @param cnt           the cnt
     * @param ratingReviews the rating reviews
     */
    public RatesAdapter(Context cnt,List<RatingReview> ratingReviews) {
        this.ratingReviews = ratingReviews;
        this.cnt = cnt;
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent,
                                           int viewType) {
        ListReviewsItemBinding binding =
                DataBindingUtil.inflate(LayoutInflater.from(parent.getContext()), R.layout.list_reviews_item, parent, false);

        findViews(binding.getRoot(), cnt);

        return new MyViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(final MyViewHolder holder, final int listPosition) {

        RatingReview serp = ratingReviews.get(listPosition);
        holder.binding.setItemReviews(serp);
        LinearLayout shopItemBackground = holder.binding.reviewsBackground;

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
    }

    @Override
    public int getItemCount() {
        return ratingReviews.size();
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