package market.free.tochka.fragmentadapters;

import android.content.Context;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import market.free.tochka.fragments.FragmentPayment;

/**
 * Fragment payments adapter.
 */
public class FragmentPaymentsAdapter extends FragmentPagerAdapter {
    final int PAGE_COUNT = 2;
    private String[] tabTitles = new String[]{"PAYMENT", "CHAT"};
    private Context context;

    /**
     * Instantiates a new Fragment payments adapter.
     *
     * @param fm      the fm
     * @param context the context
     */
    public FragmentPaymentsAdapter(FragmentManager fm, Context context) {
        super(fm);
        this.context = context;
    }

    @Override public int getCount() {
        return PAGE_COUNT;
    }

    @Override public Fragment getItem(int position) {
        return FragmentPayment.newInstance(position + 1);
    }

    @Override public CharSequence getPageTitle(int position) {
        return tabTitles[position];
    }
}