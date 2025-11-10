package market.free.tochka.activity;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatSpinner;

import java.util.Locale;

import market.free.tochka.R;
import market.free.tochka.tools.ApplicationUpdate;
import market.free.tochka.tools.UserPersistentStorage;
import market.free.tochka.helpers.BitmapCaptcha;
import market.free.tochka.models.Transaction;

import static market.free.tochka.tools.BottomMenuHelper.initBottomMenu;
import static market.free.tochka.tools.Debug.log;
import static market.free.tochka.tools.FileSystem.readStringConfig;
import static market.free.tochka.tools.Theming.applyTheme;
import static market.free.tochka.tools.UIHelper.checkSecuredActivity;
import static market.free.tochka.tools.UIHelper.isTablet;
import static market.free.tochka.tools.UIHelper.setupNonScreenShot;

/**
 * Activity for create new ticket (support query)
 */
public class ActivityTicketCreate extends AppCompatActivity {
    Context cnt;
    Button save;
    EditText edTitle, edDescription, edCapthca;
    String captcha;
    String[] spinData = {};
    String[] uuids = {};
    String finalText;
    String currentTransactionUuid = "";
    AppCompatSpinner spin;
    String defText = "No problem payments (optional)";
    private ImageView imgCapthca;
    private Bitmap img;
    RelativeLayout loader;
    LinearLayout content;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setupNonScreenShot(this);

        setContentView(R.layout.activity_ticket_create);

        ActivityStart.workData.setCurrentActivity(this.getClass().toString());

        cnt = getApplicationContext();

        loader = findViewById(R.id.linlaHeaderProgress);
        content = findViewById(R.id.ticketBackground);

        if (getIntent().getExtras() != null) {
            Bundle b = getIntent().getExtras();
            currentTransactionUuid = b.getString("transaction_uuid");
        }

        spin = findViewById(R.id.ticketSelectPayment);
        spin.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                log(spinData[position]);
                if (position == 0) {
                    currentTransactionUuid = "";
                } else {
                    currentTransactionUuid = uuids[position];
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        spinData = new String[1];
        spinData[0] = defText;
        ArrayAdapter aa = new ArrayAdapter(this, android.R.layout.simple_spinner_item, spinData);
        aa.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spin.setAdapter(aa);

        save = findViewById(R.id.ticket_save);
        edCapthca = findViewById(R.id.ticketCaptcha);
        edTitle = findViewById(R.id.ticketTitle);
        edDescription = findViewById(R.id.ticketDescription);
        imgCapthca = findViewById(R.id.captcha);

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        initBottomMenu(this, "");

        overridePendingTransition(R.anim.fadeout, R.anim.fadein);

        save.setOnClickListener(v -> {
            try {
                finalText = edDescription.getText().toString();

                finalText += "\n\n android data : ";
                finalText += "\n version app : " + ApplicationUpdate.getInstalledAppVersion(cnt);
                int version = Build.VERSION.SDK_INT;
                String versionRelease = Build.VERSION.RELEASE;
                finalText += "\n os : " + version + " (" + versionRelease + ")";
                finalText += "\n lang : " + Locale.getDefault().getDisplayLanguage();
                finalText += "\n type device : ";
                if (isTablet(cnt)) {
                    finalText += "tablet";
                } else {
                    finalText += "phone";
                }


                loader.setVisibility(View.VISIBLE);
                content.setVisibility(View.GONE);
                save.setEnabled(false);
                new RequestCreateTicketAsync().execute();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        loader.setVisibility(View.VISIBLE);
        content.setVisibility(View.GONE);

        new RequestCaptchaAsync().execute();
        new GetListPaymentsAsync().execute();

        applyTheme(this, null, cnt);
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
    public void onBackPressed() {
        Intent intentApp = new Intent(getApplicationContext(), ActivityTicketsList.class);
        startActivity(intentApp);
        finish();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        checkSecuredActivity(this);
    }

    /**
     * Request captcha image from server.
     */
    private class RequestCreateTicketAsync extends AsyncTask<Void, Void, Boolean> {

        @Override
        protected Boolean doInBackground(Void... params) {
            try {
                return ActivityStart.APIClient.createTicket(edTitle.getText().toString(), finalText, "mobile", "", "", currentTransactionUuid);
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean result) {
            if (result) {
                startActivity(new Intent(cnt, ActivityTicketsList.class));
                finish();
            } else {
                loader.setVisibility(View.GONE);
                content.setVisibility(View.VISIBLE);
                save.setEnabled(true);
                Toast.makeText(cnt,"Error create ticket",Toast.LENGTH_LONG).show();
            }
        }

        @Override
        protected void onPreExecute() {
        }

        @Override
        protected void onProgressUpdate(Void... values) {
        }
    }

    /**
     * Request captcha image from server.
     */
    private class RequestCaptchaAsync extends AsyncTask<Void, Void, Boolean> {

        @Override
        protected Boolean doInBackground(Void... params) {
            try {
                UserPersistentStorage.updateWalletInfo(cnt);
                captcha = readStringConfig(cnt, "w_captcha");
                BitmapCaptcha bitmapCaptcha = ActivityStart.APIClient.getCaptcha(captcha);
                img = bitmapCaptcha.captcha;
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
            return true;
        }

        @Override
        protected void onPostExecute(Boolean result) {
            if (result) {
                imgCapthca.setImageBitmap(img);
            } else {
                new RequestCaptchaAsync().execute();
            }
        }

        @Override
        protected void onPreExecute() {
        }

        @Override
        protected void onProgressUpdate(Void... values) {
        }
    }

    /**
     * Request all active payments async
     */
    private class GetListPaymentsAsync extends AsyncTask<Void, Void, Transaction[]> {

        @Override
        protected Transaction[] doInBackground(Void... params) {
            Transaction[] transactionShorts;
            try {
                transactionShorts = ActivityStart.APIClient.listTransactions();
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
            return transactionShorts;
        }

        @Override
        protected void onPostExecute(Transaction[] result) {
            if (result != null) {
                int count = 0;
                for (Transaction aShort : result) {
                    if (!aShort.getCurrentStatus().equals("SUCCESS")) {
                        count++;
                    }
                }
                spinData = new String[count + 1];
                uuids = new String[count + 1];
                uuids[0] = "";
                spinData[0] = defText;
                int j = 1;
                if (result.length >= 1) {
                    for (Transaction transactionShort : result) {
                        if (!transactionShort.getCurrentStatus().equals("SUCCESS")) {
                            spinData[j] = transactionShort.getCreatedAtString() + " " + transactionShort.getDescription();
                            uuids[j] = transactionShort.getUuid();
                            j++;
                        }
                    }
                }
                ArrayAdapter aa = new ArrayAdapter(cnt, android.R.layout.simple_spinner_item, spinData);
                spin.setAdapter(aa);
            }
            loader.setVisibility(View.GONE);
            content.setVisibility(View.VISIBLE);
        }

        @Override
        protected void onPreExecute() {
        }

        @Override
        protected void onProgressUpdate(Void... values) {
        }
    }
}
