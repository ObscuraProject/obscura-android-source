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
import android.widget.TextView;
import android.widget.Toast;

import market.free.tochka.activity.ActivityPurchase;
import market.free.tochka.R;

import static market.free.tochka.tools.Theming.applyTheme;
import static market.free.tochka.tools.Validation.isProbablyValidUSZipCode;

public class FragmentPurchaseAddress extends Fragment {
    View view;
    Context cnt;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_purchase_address, container, false);
        cnt = container.getContext();

        ((ActivityPurchase)getActivity()).setCurentStep(1);

        applyTheme(null ,view,cnt);

        final Button bStep1 = view.findViewById(R.id.dealButtonGoToStep1);
        bStep1.setOnClickListener(view -> clickFirstStepButton());

        return view;
    }

    private void clickFirstStepButton(){
        if(((TextView)view.findViewById(R.id.edOderFirstName)).getText().length()>0 &&
                ((TextView) view.findViewById(R.id.edOrderLastName)).getText().length()>0 &&
                ((TextView) view.findViewById(R.id.edOrderAddress1)).getText().length()>0 &&
                //((TextView) view.findViewById(R.id.edOrderAddress2)).getText().length()>0 &&
                ((TextView) view.findViewById(R.id.edOrderCity)).getText().length()>0 &&
                ((TextView) view.findViewById(R.id.edOrderState)).getText().length()>0 &&
                ((TextView) view.findViewById(R.id.edOrderZip)).getText().length()>0 &&
                isProbablyValidUSZipCode(((TextView) view.findViewById(R.id.edOrderZip)).getText())
        ){

            String address = "";
            address += ((TextView) view.findViewById(R.id.edOderFirstName)).getText() + " ";
            address += ((TextView) view.findViewById(R.id.edOrderLastName)).getText() + " ,";
            address += ((TextView) view.findViewById(R.id.edOrderAddress1)).getText() + " ,";
            address += ((TextView) view.findViewById(R.id.edOrderAddress2)).getText() + " ,";
            address += ((TextView) view.findViewById(R.id.edOrderCity)).getText() + " ,";
            address += ((TextView) view.findViewById(R.id.edOrderState)).getText() + " ,";
            address += ((TextView) view.findViewById(R.id.edOrderZip)).getText() + " ,";

            ((ActivityPurchase)getActivity()).setAddress(address);

            loadFragment();
        }else{
            if(((TextView)view.findViewById(R.id.edOderFirstName)).getText().length()==0){
                Toast.makeText(cnt,"Enter first name",Toast.LENGTH_LONG).show();
            }
            if(((TextView)view.findViewById(R.id.edOrderLastName)).getText().length()==0){
                Toast.makeText(cnt,"Enter last name",Toast.LENGTH_LONG).show();
            }
            if(((TextView)view.findViewById(R.id.edOrderAddress1)).getText().length()==0){
                Toast.makeText(cnt,"Enter address",Toast.LENGTH_LONG).show();
            }
            if(((TextView)view.findViewById(R.id.edOrderCity)).getText().length()==0){
                Toast.makeText(cnt,"Enter city",Toast.LENGTH_LONG).show();
            }
            if(((TextView)view.findViewById(R.id.edOrderState)).getText().length()==0){
                Toast.makeText(cnt,"Enter state",Toast.LENGTH_LONG).show();
            }
            if(((TextView)view.findViewById(R.id.edOrderZip)).getText().length()==0){
                Toast.makeText(cnt,"Enter zip code",Toast.LENGTH_LONG).show();
            }
            if(!isProbablyValidUSZipCode(((TextView) view.findViewById(R.id.edOrderZip)).getText())){
                Toast.makeText(cnt,"Enter check zip code",Toast.LENGTH_LONG).show();
            }
        }
    }

    void loadFragment(){
        FragmentManager fm = getFragmentManager();
        FragmentTransaction fragmentTransaction = fm.beginTransaction();

        fragmentTransaction.setCustomAnimations(R.anim.anim_fragment_wallet_slide_left,R.anim.anim_fragment_wallet_slide_left_exit,R.anim.anim_fragment_wallet_slide_right,R.anim.anim_fragment_wallet_slide_right_exit);

        Fragment fragment = new FragmentPurchaseWallet();
        fragmentTransaction.replace(R.id.purchaseMainFragment, fragment,"purchaseWallet");
        fragmentTransaction.addToBackStack("purchaseMain");
        fragmentTransaction.commit();
    }
}
