package market.free.tochka.activity;

import android.app.Fragment;
import android.app.FragmentManager;
import android.app.FragmentTransaction;
import android.content.Context;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import market.free.tochka.fragments.FragmentAuthChoice;
import market.free.tochka.R;

import static market.free.tochka.tools.Theming.applyTheme;
import static market.free.tochka.tools.UIHelper.checkSecuredActivity;
import static market.free.tochka.tools.UIHelper.setupNonScreenShot;

/**
 * Authentication activity
 * Handles logging in and register
 */
public class ActivityAuth extends AppCompatActivity {

    Context cnt;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setupNonScreenShot(this);

        setContentView(R.layout.activity_auth);

        ActivityStart.workData.setCurrentActivity(this.getClass().toString());

        cnt = getApplicationContext();

        /**
         * starting main fragment for choice form
         */
        FragmentManager fm = getFragmentManager();
        FragmentTransaction fragmentTransaction = fm.beginTransaction();
        Fragment fragment = new FragmentAuthChoice();
        fragmentTransaction.replace(R.id.authFrame, fragment);
        fragmentTransaction.commit();

        applyTheme(this, null, cnt);
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        checkSecuredActivity(this);
    }

}
