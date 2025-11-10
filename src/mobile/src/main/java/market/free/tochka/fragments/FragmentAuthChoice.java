package market.free.tochka.fragments;

import android.app.Fragment;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import market.free.tochka.R;

/**
 * Fragment auth choice.
 */
public class FragmentAuthChoice extends Fragment {

    View view;
    Context cnt;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_auth_choise, container, false);
        cnt = container.getContext();

        Button register = view.findViewById(R.id.buttonRegisterLayout);
        register.setOnClickListener((View view) -> Tools.loadFragmentWithParam(this, new FragmentAuthRegister(),R.id.authFrame,"authRegister","authMain"));

        TextView login = view.findViewById(R.id.buttonSignInLayout);
        login.setOnClickListener((View view) -> Tools.loadFragmentWithParam(this, new FragmentAuthLoginForm(),R.id.authFrame,"authLoginForm","authMain"));

        return view;
    }
}
