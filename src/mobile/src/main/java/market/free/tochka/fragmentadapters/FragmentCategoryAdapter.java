package market.free.tochka.fragmentadapters;

import android.content.Context;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;


import market.free.tochka.fragments.FragmentCategory;
import market.free.tochka.models.Category;
import market.free.tochka.stores.CatalogSyncStore;

/**
 * Fragment category adapter.
 */
public class FragmentCategoryAdapter extends FragmentPagerAdapter {
    private Context context;

    Category[] categories = null;

    /**
     * Instantiates a new Fragment category adapter.
     *
     * @param fm      the fm
     * @param context the context
     */
    public FragmentCategoryAdapter(FragmentManager fm, Context context) {
        super(fm);
        this.context = context;

        try{
            categories = CatalogSyncStore.getInstance().getCategories();
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    @Override public int getCount() {
        return categories.length;
    }

    @Override public Fragment getItem(int position) {
        return FragmentCategory.newInstance(position + 1);
    }

    @Override public CharSequence getPageTitle(int position) {
        try{
            return categories[position].getNameEn();
        }catch (Exception e){
            e.printStackTrace();
            return "";
        }
    }
}