package market.free.tochka.adapters;

import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.StrictMode;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.BindingAdapter;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import market.free.tochka.config.ConfigKeys;
import market.free.tochka.databinding.ItemCategoryFilterBinding;
import market.free.tochka.helpers.ImageClassCur;
import market.free.tochka.R;
import market.free.tochka.models.Category;
import market.free.tochka.stores.CategoryImageSyncStore;

import static android.app.Activity.RESULT_OK;
import static market.free.tochka.tools.Theming.applyTheme;

/**
 * Catalog adapter.
 */
public class CatalogAdapter extends RecyclerView.Adapter<CatalogAdapter.MyViewHolder> {

    Context cnt;
    private List<Category> categories;
    private AppCompatActivity act;

    /**
     * The type My view holder.
     */
    public static class MyViewHolder extends RecyclerView.ViewHolder {

        ItemCategoryFilterBinding binding;

        public MyViewHolder(ItemCategoryFilterBinding itemBinding) {
            super(itemBinding.getRoot());
            this.binding = itemBinding;
        }
    }

    /**
     * Instantiates a new Catalog adapter.
     *
     * @param cnt        the cnt
     * @param categories the categories
     */
    public CatalogAdapter(AppCompatActivity act, Context cnt, List<Category> categories) {
        this.categories = categories;
        this.cnt = cnt;
        this.act = act;
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent,
                                                       int viewType) {
        ItemCategoryFilterBinding binding =
                DataBindingUtil.inflate(LayoutInflater.from(parent.getContext()), R.layout.item_category_filter, parent, false);

        applyTheme(null, binding.getRoot(), cnt);

        return new MyViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(final MyViewHolder holder, final int listPosition) {
        Category category = categories.get(listPosition);
        holder.binding.setItem(category);

        RelativeLayout item = holder.binding.categoryMainRelative;
        item.setOnClickListener((v)->{
                Integer tid = category.getId();
                Intent returnIntent = new Intent();
                if (listPosition != 0) {
                    returnIntent.putExtra(ConfigKeys.filterCategoryId, tid);
                    returnIntent.putExtra(ConfigKeys.filterCategory, "++" + category.getNameEn());
                } else {
                    returnIntent.putExtra(ConfigKeys.filterCategoryId, tid);
                    returnIntent.putExtra(ConfigKeys.filterCategory, "+" + category.getNameEn());
                }
                act.setResult(RESULT_OK, returnIntent);
                act.finish();
        });
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    /**
     * Request catalog images async
     */
    private static class RequestCatalogImageItemAsync extends AsyncTask<ImageClassCur, Void, ImageClassCur> {

        @Override
        protected ImageClassCur doInBackground(ImageClassCur... params) {
            String path = params[0].curName;
            params[0].curBitmap = CategoryImageSyncStore.getInstance().getCategoryImage(path,200,200);
            return params[0];
        }

        @Override
        protected void onPostExecute(final ImageClassCur result) {
            if(result.curBitmap !=null) {
                result.curImgView.setImageBitmap(result.curBitmap);
            }

        }

        @Override
        protected void onPreExecute() {}

        @Override
        protected void onProgressUpdate(Void... values) {}
    }

    @BindingAdapter("bind:imageItemUrl")
    public static void loadItemImage(ImageView imageView, Integer path) {
        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
        StrictMode.setThreadPolicy(policy);

        ImageClassCur ivd = new ImageClassCur();
        ivd.curImgView = imageView;
        ivd.curName = path.toString();
        new RequestCatalogImageItemAsync().execute(ivd);
    }
}