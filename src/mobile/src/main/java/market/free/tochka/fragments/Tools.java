package market.free.tochka.fragments;

import android.app.Fragment;
import android.app.FragmentManager;
import android.app.FragmentTransaction;

import market.free.tochka.R;

/**
 * Tools fragments.
 */
public class Tools {
    /**
     * Load fragment with param.
     *
     * @param fr       the fr
     * @param fragment the fragment
     * @param id       the id
     * @param to       the to
     * @param from     the from
     */
    public static void loadFragmentWithParam(Fragment fr, Fragment fragment, Integer id, String to, String from){ //TODO add animation type to all styles
        FragmentManager fm = fr.getFragmentManager();
        FragmentTransaction fragmentTransaction = fm.beginTransaction();
        fragmentTransaction.setCustomAnimations(R.anim.anim_fragment_login_remove_old,R.anim.anim_fragment_login_show_new);
        fragmentTransaction.replace(id, fragment,to);
        fragmentTransaction.addToBackStack(from);
        fragmentTransaction.commit();
    }
}
