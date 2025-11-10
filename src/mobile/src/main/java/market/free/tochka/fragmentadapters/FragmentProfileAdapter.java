package market.free.tochka.fragmentadapters;

import android.content.Context;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import market.free.tochka.fragments.FragmentProfile;

/**
 * Fragment profile adapter.
 */
public class FragmentProfileAdapter extends FragmentPagerAdapter {
    final int PAGE_COUNT = 3;
    private String[] tabTitles = new String[]{"PROFILE", "PAYMENTS", "ENCRYPTION"};
    private Context context;

    /**
     * Instantiates a new Fragment profile adapter.
     *
     * @param fm      the fm
     * @param context the context
     */
    public FragmentProfileAdapter(FragmentManager fm, Context context) {
        super(fm);
        this.context = context;
    }

    @Override public int getCount() {
        return PAGE_COUNT;
    }

    @Override public Fragment getItem(int position) {
        return FragmentProfile.newInstance(position + 1);
    }

    @Override public CharSequence getPageTitle(int position) {
        return tabTitles[position];
    }
}