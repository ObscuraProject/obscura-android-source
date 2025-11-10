package market.free.tochka.activity;

import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatAutoCompleteTextView;

import market.free.tochka.R;
import market.free.tochka.models.Country;
import market.free.tochka.stores.CountrySyncStore;

import static market.free.tochka.tools.BottomMenuHelper.initBottomMenu;
import static market.free.tochka.tools.Theming.applyTheme;
import static market.free.tochka.tools.UIHelper.checkSecuredActivity;
import static market.free.tochka.tools.UIHelper.setupNonScreenShot;

/**
 * The type Activity item package edit.
 */
public class ActivityItemPackageEdit extends AppCompatActivity {

    final String[] currencies = {"ETH", "BTC", "USD", "EUR", "AUD", "GBP", "RUB"};
    Context cnt;
    String uuid, type;
    String title, price, from, to;
    EditText titleEdit, priceEdit;
    Button package_item_save, delete;
    Spinner currency;
    String[] stringShippingTo;
    RelativeLayout linlaHeaderProgress;
    LinearLayout mainContent;
    AppCompatAutoCompleteTextView textEditShipmentTo, textEditShipmentFrom;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setupNonScreenShot(this);

        setContentView(R.layout.activity_item_package_edit);

        try {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        } catch (Exception e) {
            e.printStackTrace();
        }

        ActivityStart.workData.setCurrentActivity(this.getClass().toString());

        cnt = getApplicationContext();

        uuid = getIntent().getExtras().getString("uuid", "");
        type = getIntent().getExtras().getString("type", "");
        title = getIntent().getExtras().getString("title", "");
        price = getIntent().getExtras().getString("price", "");
        from = getIntent().getExtras().getString("from", "");
        to = getIntent().getExtras().getString("to", "");


        titleEdit = findViewById(R.id.packageEditTitle);
        priceEdit = findViewById(R.id.packageEditPrice);
        package_item_save = findViewById(R.id.package_item_save);
        currency = findViewById(R.id.packageCurrency);
        delete = findViewById(R.id.package_item_delete);

        if (type.equals("new")) {
            delete.setVisibility(View.GONE);
        }

        delete.setOnClickListener(v -> {
            try {
                if (ActivityStart.APIClient.deleteItemPackage(uuid, type)) {
                    Intent intentApp = new Intent(cnt, ActivityItemPackages.class);
                    Bundle bundle = new Bundle();
                    bundle.putString("uuid", uuid);
                    intentApp.putExtras(bundle);
                    startActivity(intentApp);
                    finish();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        ArrayAdapter<String> adapter = new ArrayAdapter<>(cnt, android.R.layout.simple_spinner_item, currencies);
        currency.setAdapter(adapter);

        linlaHeaderProgress = findViewById(R.id.linlaHeaderProgress);
        mainContent = findViewById(R.id.mainContent);

        linlaHeaderProgress.setVisibility(View.GONE);
        mainContent.setVisibility(View.VISIBLE);

        titleEdit.setText(title);
        priceEdit.setText(price);


        Country[] countries = CountrySyncStore.getInstance().getCountries();
        stringShippingTo = new String[countries.length];
        for (int i = 0; i < countries.length; i++) {
            stringShippingTo[i] = countries[i].getName();
        }

        ArrayAdapter<String> adapterFilterShippingTo = new ArrayAdapter<>(cnt, android.R.layout.simple_spinner_item, stringShippingTo);

        textEditShipmentTo = findViewById(R.id.textEditShipmentTo);
        textEditShipmentTo.setAdapter(adapterFilterShippingTo);
        textEditShipmentTo.setText(to);

        textEditShipmentFrom = findViewById(R.id.textEditShipmentFrom);
        textEditShipmentFrom.setAdapter(adapterFilterShippingTo);
        textEditShipmentFrom.setText(from);

        package_item_save.setOnClickListener(v -> {
            title = titleEdit.getText().toString();
            to = textEditShipmentTo.getText().toString();
            from = textEditShipmentFrom.getText().toString();
            price = priceEdit.getText().toString();

            linlaHeaderProgress.setVisibility(View.VISIBLE);
            mainContent.setVisibility(View.GONE);

            new RequestSaveInfo().execute();
        });

        initBottomMenu(this, "");

        overridePendingTransition(R.anim.fadeout, R.anim.fadein);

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
        finish();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        checkSecuredActivity(this);
    }

    /**
     * APIMobileAppResponse package item query.
     */
    class RequestSaveInfo extends AsyncTask<Void, Void, Boolean> {
        @Override
        protected Boolean doInBackground(Void... voids) {
            try {
                if (type.equals("new")) type = "";
                if (ActivityStart.APIClient.saveItemPackage(uuid, type, "mail", to, from, Float.parseFloat(price), title, currency.getSelectedItem().toString())) {
                    return true;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return false;
        }

        @Override
        protected void onPostExecute(Boolean items) {
            if (items) {
                Intent intentApp = new Intent(cnt, ActivityItemPackages.class);
                Bundle bundle = new Bundle();
                bundle.putString("uuid", uuid);
                intentApp.putExtras(bundle);
                startActivity(intentApp);
                finish();
            } else {
                linlaHeaderProgress.setVisibility(View.GONE);
                mainContent.setVisibility(View.VISIBLE);
            }
        }
    }
}
