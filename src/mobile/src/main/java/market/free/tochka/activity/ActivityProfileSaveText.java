package market.free.tochka.activity;

import android.os.AsyncTask;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;

import market.free.tochka.R;

import static market.free.tochka.tools.FileSystem.readStringConfig;
import static market.free.tochka.tools.FileSystem.writeStringConfig;
import static market.free.tochka.tools.Theming.applyTheme;
import static market.free.tochka.tools.UIHelper.checkSecuredActivity;
import static market.free.tochka.tools.UIHelper.setupNonScreenShot;

/**
 * Activity helper for save long text in profile.
 */
public class ActivityProfileSaveText extends AppCompatActivity {

    Integer state = 1;
    Button btn;
    TextView txt;
    String data;
    String field;

    RelativeLayout loader, mainContent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setupNonScreenShot(this);

        setContentView(R.layout.activity_profile_save_text);

        ActivityStart.workData.setCurrentActivity(this.getClass().toString());

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        loader = findViewById(R.id.linlaHeaderProgress);
        mainContent = findViewById(R.id.mainContent);

        txt = findViewById(R.id.profile_text);
        btn = findViewById(R.id.profile_save);

        if (getIntent().getExtras() != null) {
            setTitle(getIntent().getExtras().getString("title"));
            field = getIntent().getExtras().getString("field");
        }

        data = readStringConfig(getApplicationContext(), field);
        txt.setText(data);

        btn.setOnClickListener((View v) -> {
            switch (state) {
                case 1:
                    if(txt.getText().length()>0){
                        loader.setVisibility(View.VISIBLE);
                        mainContent.setVisibility(View.GONE);
                        new RequestSaveAsync().execute();
                    }else{
                        View parentLayout = findViewById(android.R.id.content);
                        Snackbar.make(parentLayout, "Enter data", Snackbar.LENGTH_LONG).show();
                    }
                    break;
                case 2:

                    break;
            }

        });

        loader.setVisibility(View.GONE);
        mainContent.setVisibility(View.VISIBLE);

        applyTheme(this, null, getApplicationContext());
    }

    /**
     * Request captcha image from server.
     */
    private class RequestSaveAsync extends AsyncTask<Void, Void, Boolean> {

        @Override
        protected Boolean doInBackground(Void... params) {
            try {
                return ActivityStart.APIClient.saveSettings(field.replace("profile_",""), txt.getText().toString());
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean result) {
            if (result) {
                writeStringConfig(getApplicationContext(), field, txt.getText().toString());
                finish();
            } else {
                View parentLayout = findViewById(android.R.id.content);
                Snackbar.make(parentLayout, "Not valid data, check field", Snackbar.LENGTH_LONG).show();
                loader.setVisibility(View.GONE);
                mainContent.setVisibility(View.VISIBLE);
            }
        }

        @Override
        protected void onPreExecute() {
        }

        @Override
        protected void onProgressUpdate(Void... values) {
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                onBackPressed();
                return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        checkSecuredActivity(this);
    }
}
