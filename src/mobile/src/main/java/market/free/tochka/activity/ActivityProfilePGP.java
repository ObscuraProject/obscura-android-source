package market.free.tochka.activity;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import net.kibotu.pgp.Pgp;

import market.free.tochka.R;

import static market.free.tochka.tools.Theming.applyTheme;
import static market.free.tochka.tools.UIHelper.checkSecuredActivity;
import static market.free.tochka.tools.UIHelper.setupNonScreenShot;

/**
 * Activity for setup PGP keys
 */
public class ActivityProfilePGP extends AppCompatActivity {

    Integer state = 1;
    Button btn;
    TextView txt;
    String pgp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setupNonScreenShot(this);

        setContentView(R.layout.activity_profile_pgp);

        ActivityStart.workData.setCurrentActivity(this.getClass().toString());

        txt = findViewById(R.id.profile_pgp_text);
        btn = findViewById(R.id.profile_pgp_save);

        btn.setOnClickListener((View v) -> {
            switch (state) {
                case 1:
                    if (txt.getText().length() > 0) {
                        pgp = txt.getText().toString();
                        try {
                            Pgp.setPublicKey(pgp);
                            Pgp.encrypt("test");
                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(getApplicationContext(), getString(R.string.profile_pgp_pgp_not_valid), Toast.LENGTH_LONG).show();
                            break;
                        }
                        try {
                            String key = ActivityStart.APIClient.saveSettingsPGP(1, pgp, "");
                            txt.setText("");
                            txt.setHint(getString(R.string.profile_pgp_hint_enter_decrypt_message));
                            btn.setText(getString(R.string.profile_pgp_save));

                            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                            ClipData clip = ClipData.newPlainText("pgp", key);
                            clipboard.setPrimaryClip(clip);
                            Toast.makeText(getApplicationContext(), getString(R.string.profile_pgp_text_copied_to_clipboard_to_decrypt), Toast.LENGTH_LONG).show();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } else {
                        Toast.makeText(getApplicationContext(), getString(R.string.profile_pgp_pgp_not_valid), Toast.LENGTH_LONG).show();
                    }
                    break;
                case 2:
                    if (txt.getText().length() > 0) {
                        try {
                            ActivityStart.APIClient.saveSettingsPGP(1, pgp, txt.getText().toString());
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        finish();
                    }
                    break;
            }

        });

        applyTheme(this, null, getApplicationContext());
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        checkSecuredActivity(this);
    }
}
