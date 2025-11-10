package market.free.tochka.fragments;

import android.app.FragmentManager;
import android.app.FragmentTransaction;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import android.app.Fragment;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import market.free.tochka.R;
import market.free.tochka.tools.Strings;

import static market.free.tochka.tools.FileSystem.readStringConfig;
import static market.free.tochka.tools.Theming.applyTheme;
import static market.free.tochka.tools.UserPersistentStorage.getFinalBalance;
import static market.free.tochka.tools.UIHelper.findViews;

/**
 * Fragment wallet list.
 */
public class FragmentWalletList extends Fragment {

    View view;
    Context cnt;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_wallet_list, container, false);
        cnt = container.getContext();

        LinearLayout walletListButtons = view.findViewById(R.id.walletListButtons);

        getActivity().setTitle(getString(R.string.wallet_title));

        String[] wallet_name = {"bitcoin","etherium"};
        String[] wallet_short = {"btc","eth"};

        View to_add = view;

        for(int i=0;i<wallet_name.length;i++){
            to_add = inflater.inflate(R.layout.wallet_list_item, walletListButtons);

            String amount = readStringConfig(cnt,wallet_short[i]+"_balance");

            TextView walletListName = to_add.findViewById(R.id.walletListName);
            walletListName.setId(View.NO_ID);
            walletListName.setText(Strings.capitalizeFirstLetter(wallet_name[i]));

            TextView walletListDescription = to_add.findViewById(R.id.walletListDescription);
            walletListDescription.setId(View.NO_ID);
            walletListDescription.setText(getString(R.string.wallet_touch_to_funds));

            TextView ticker = to_add.findViewById(R.id.walletListAmount);
            ticker.setId(View.NO_ID);
            ticker.setText(amount + " "+wallet_short[i].toUpperCase());

            RelativeLayout walletButton = to_add.findViewById(R.id.walletListButton_new);
            walletButton.setId(View.NO_ID);
            final int j = i;
            walletButton.setOnClickListener((View v) -> loadFragment(wallet_name[j],wallet_short[j]));

        }

        applyTheme(null, to_add, container.getContext());
        findViews(to_add,container.getContext());

        ((TextView) view.findViewById(R.id.walletFinalBalance)).setText("$ " + getFinalBalance(cnt));

        return view;
    }

    /**
     * Load fragment.
     *
     * @param wallet       the wallet
     * @param wallet_short the wallet short
     */
    void loadFragment(String wallet,String wallet_short){
        FragmentManager fm = getFragmentManager();
        FragmentTransaction fragmentTransaction = fm.beginTransaction();

        fragmentTransaction.setCustomAnimations(R.anim.anim_fragment_wallet_slide_left,R.anim.anim_fragment_wallet_slide_left_exit,R.anim.anim_fragment_wallet_slide_right,R.anim.anim_fragment_wallet_slide_right_exit);

        Fragment fragment = FragmentWalletData.newInstance(wallet,wallet_short);
        fragmentTransaction.replace(R.id.walletMainFragment, fragment,"walletData");
        fragmentTransaction.addToBackStack("walletMain");
        fragmentTransaction.commit();
    }
}
