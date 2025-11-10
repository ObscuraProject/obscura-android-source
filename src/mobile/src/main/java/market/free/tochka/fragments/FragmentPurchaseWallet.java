package market.free.tochka.fragments;

import android.app.Fragment;
import android.app.FragmentManager;
import android.app.FragmentTransaction;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import market.free.tochka.activity.ActivityPurchase;
import market.free.tochka.R;

import static market.free.tochka.tools.Theming.applyTheme;

public class FragmentPurchaseWallet extends Fragment {
    View view;
    Context cnt;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_purchase_wallet, container, false);
        cnt = container.getContext();

        applyTheme(null ,view,cnt);

        ((ActivityPurchase)getActivity()).setCurentStep(2);

        final Button bStep2 = view.findViewById(R.id.dealButtonGoToStep2);
        bStep2.setOnClickListener(view -> {
            clickSecondStepButton();
            applyTheme(null ,view,cnt);
        });

        return view;
    }

    private void clickSecondStepButton(){

        RadioGroup rg = view.findViewById(R.id.paymetType);
        final String value = ((RadioButton)view.findViewById(rg.getCheckedRadioButtonId())).getText().toString();

        ((ActivityPurchase)getActivity()).setWalletType(value);

        loadFragment();
    }

    void loadFragment(){
        FragmentManager fm = getFragmentManager();
        FragmentTransaction fragmentTransaction = fm.beginTransaction();

        fragmentTransaction.setCustomAnimations(R.anim.anim_fragment_wallet_slide_left,R.anim.anim_fragment_wallet_slide_left_exit,R.anim.anim_fragment_wallet_slide_right,R.anim.anim_fragment_wallet_slide_right_exit);

        Fragment fragment = new FragmentPurchaseConfirm();
        fragmentTransaction.replace(R.id.purchaseMainFragment, fragment,"purchaseConfirm");
        fragmentTransaction.addToBackStack("purchaseWallet");
        fragmentTransaction.commit();
    }
}
