package market.free.tochka.activity;

import android.app.Fragment;
import android.app.FragmentManager;
import android.app.FragmentTransaction;
import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import net.kibotu.pgp.Pgp;

import market.free.tochka.fragments.FragmentPurchaseAddress;
import market.free.tochka.R;

import static market.free.tochka.tools.BottomMenuHelper.initBottomMenu;
import static market.free.tochka.tools.FileSystem.readStringConfig;
import static market.free.tochka.tools.Theming.applyTheme;
import static market.free.tochka.tools.UIHelper.addKeyboardListener;
import static market.free.tochka.tools.UIHelper.checkSecuredActivity;
import static market.free.tochka.tools.UIHelper.setupNonScreenShot;

/**
 * Activity for make purchase.
 */
public class ActivityPurchase extends AppCompatActivity {
    String userName = "";
    String itemId = "";
    String hash = "";
    TextView step1, step2, step3;
    String address = "";
    String title, desc;
    Context cnt;
    String storePGP;
    String wallet_type;
    String cur_pay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setupNonScreenShot(this);

        setContentView(R.layout.activity_purchase);

        ActivityStart.workData.setCurrentActivity(this.getClass().toString());

        cnt = getApplicationContext();

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        Bundle b = getIntent().getExtras();
        title = b.getString("title");
        desc = b.getString("desc");
        userName = b.getString("username");
        itemId = b.getString("id");
        hash = b.getString("hash");
        storePGP = b.getString("pgp");
        cur_pay = b.getString("cur_pay");

        setTitle(title);

        step1 = findViewById(R.id.dealTextStep1);
        step2 = findViewById(R.id.dealTextStep2);
        step3 = findViewById(R.id.dealTextStep3);

        loadFragment();

        initBottomMenu(this, "");

        addKeyboardListener(this, R.id.defaultBackgroundRelative);

        applyTheme(this, null, cnt);
    }

    /**
     * Load fragment.
     */
    void loadFragment() {
        FragmentManager fm = getFragmentManager();
        FragmentTransaction fragmentTransaction = fm.beginTransaction();

        Fragment fragment = new FragmentPurchaseAddress();
        fragmentTransaction.replace(R.id.purchaseMainFragment, fragment);

        fragmentTransaction.commit();
    }

    public String getItemName() {
        return title;
    }

    public String getDesc() {
        return desc;
    }

    public String getWalletType() {
        return wallet_type;
    }

    public void setWalletType(String wallet_type) {
        this.wallet_type = wallet_type;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getUserName() {
        return userName;
    }

    public String getItemId() {
        return itemId;
    }

    public void setCurentStep(Integer i) {
        switch (i) {
            case 1:
                step1.setBackgroundResource(R.drawable.rounded_text_state_active);

                step2.setBackgroundResource(R.drawable.rounded_text_state_inactive);
                step2.setText("2");

                step3.setBackgroundResource(R.drawable.rounded_text_state_inactive);
                step3.setText("3");
                break;
            case 2:
                step1.setBackgroundResource(R.drawable.rounded_text_state_finish);
                step1.setText("✓");

                step2.setBackgroundResource(R.drawable.rounded_text_state_active);

                step3.setBackgroundResource(R.drawable.rounded_text_state_inactive);
                step3.setText("3");
                break;
            case 3:
                step1.setBackgroundResource(R.drawable.rounded_text_state_finish);
                step1.setText("✓");
                step2.setBackgroundResource(R.drawable.rounded_text_state_finish);
                step2.setText("✓");
                step3.setBackgroundResource(R.drawable.rounded_text_state_active);
                break;
            default:

                break;
        }

        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.toggleSoftInput(InputMethodManager.SHOW_FORCED, 0);

        applyTheme(this, null, cnt);
    }

    public String getCurPay() {
        return cur_pay;
    }

    public void makeDeal() {
        setCurentStep(3);
        Fragment mapFragment = getFragmentManager().findFragmentById(R.id.purchaseMainFragment);
        mapFragment.getView().setVisibility(View.GONE);

        RelativeLayout linlaHeaderProgress = findViewById(R.id.linlaHeaderProgress);
        linlaHeaderProgress.setVisibility(View.VISIBLE);
        new MakePurchaseAsync().execute("");
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                onBackPressed();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        checkSecuredActivity(this);
    }

    /**
     * Make purchase (request)
     */
    private class MakePurchaseAsync extends AsyncTask<String, Void, Boolean> {

        @Override
        protected Boolean doInBackground(String... params) {
            String quantity = "1";//quant.getText().toString();
            String ship_id = readStringConfig(cnt, "cur_payment_shiptype_id");

            String encryptAddress = "";
            try {
                Pgp.setPublicKey(storePGP);
                encryptAddress = Pgp.encrypt(address);
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
            try {
                return ActivityStart.APIClient.makeReservation(userName, itemId, hash, wallet_type.toLowerCase(), quantity, encryptAddress, ship_id);
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean result) {
            if (result) {
                Intent intentApp = new Intent(getApplicationContext(), ActivityPayments.class);
                startActivity(intentApp);
                finish();
            } else {
                Toast.makeText(cnt, getString(R.string.purchase_error_transaction), Toast.LENGTH_LONG).show();
                finish();
            }
        }

        @Override
        protected void onPreExecute() {
        }

        @Override
        protected void onProgressUpdate(Void... values) {
        }
    }
}
