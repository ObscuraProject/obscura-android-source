package market.free.tochka.activity;

import android.animation.Animator;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.arch.core.util.Function;
import androidx.transition.Fade;
import androidx.transition.Transition;
import androidx.transition.TransitionManager;

import market.free.tochka.api.TochkaAPIClient;
import market.free.tochka.config.Config;
import market.free.tochka.config.ConfigKeys;
import market.free.tochka.R;
import market.free.tochka.helpers.WorkData;

import static market.free.tochka.tools.FileSystem.readStringConfig;
import static market.free.tochka.tools.Theming.applyTheme;
import static market.free.tochka.tools.UIHelper.checkSecuredActivity;
import static market.free.tochka.tools.UIHelper.setupNonScreenShot;
import static market.free.tochka.tools.UserPersistentStorage.userIsAuthenticated;

/**
 * Core activity where starting all working class.
 */
public class ActivityStart extends AppCompatActivity {

    public static TochkaAPIClient APIClient;
    public static WorkData workData;

    LinearLayout logo;
    Context cnt;
    int animationDuration = 1000;
    /**
     * The On connection established. (tor)
     */
    Function<Void, Void> onConnectionEstablished = input -> {
        launchMainActivity();
        return null;
    };
    /**
     * The On connection exception. (tor)
     */
    Function<Exception, Void> onConnectionException = new Function<Exception, Void>() {
        @Override
        public Void apply(Exception input) {
            showError(input);
            startConnect(cnt);
            return null;
        }
    };

    /**
     * Show logo animation.
     */
    void showLogo() {
        logo.animate()
                .alpha(1f)
                .setDuration(animationDuration)
                .setListener(new Animator.AnimatorListener() {
                    @Override
                    public void onAnimationStart(Animator animation) {
                        logo.setVisibility(View.VISIBLE);
                    }

                    @Override
                    public void onAnimationEnd(Animator animation) {
                        hideLogo();
                    }

                    @Override
                    public void onAnimationCancel(Animator animation) {

                    }

                    @Override
                    public void onAnimationRepeat(Animator animation) {

                    }
                });
    }

    /**
     * Hide logo animation.
     */
    void hideLogo() {
        logo.animate()
                .alpha(0f)
                .setDuration(animationDuration)
                .setListener(new Animator.AnimatorListener() {
                    @Override
                    public void onAnimationStart(Animator animation) {
                        logo.setVisibility(View.VISIBLE);
                    }

                    @Override
                    public void onAnimationEnd(Animator animation) {
                        logo.setVisibility(View.INVISIBLE);
                        showLogo();
                    }

                    @Override
                    public void onAnimationCancel(Animator animation) {

                    }

                    @Override
                    public void onAnimationRepeat(Animator animation) {

                    }
                });
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setupNonScreenShot(this);

        setContentView(R.layout.activity_start);

        cnt = getApplicationContext();

        if(APIClient == null || workData == null) {
            startConnect(cnt);
        }else{
            launchMainActivity();
        }

        //NotyJobService.scheduleJob(context);import android.arch.core.util.Function;

        //start flashing logo
        logo = findViewById(R.id.startLogo);
        hideLogo();
        Transition transition = new Fade();
        transition.setDuration(600);
        transition.addTarget(R.id.image);
        TransitionManager.beginDelayedTransition(logo, transition);

        overridePendingTransition(R.anim.fadeout, R.anim.fadein);

        applyTheme(this, null, cnt);
    }

    private void launchMainActivity() {
        Intent intentApp;
        if (userIsAuthenticated(cnt)) {
            intentApp = new Intent(cnt, ActivitySearchForm.class);
            startActivity(intentApp);
        } else {
            intentApp = new Intent(cnt, ActivityAuth.class);
            startActivity(intentApp);
        }
    }

    private void showError(final Exception err) {

        final ActivityStart activity = this;

        activity.runOnUiThread(() -> {
            Toast toast = Toast.makeText(activity, err.toString(), Toast.LENGTH_LONG);
            toast.show();
        });
    }

    /**
     * Start connect to tor service
     *
     * @param context the context
     */
    public void startConnect(Context context) {
        workData = new WorkData(context);

        try {
            APIClient = new TochkaAPIClient(
                    Config.API_URL,
                    context,
                    onConnectionEstablished,
                    onConnectionException
            );
            APIClient.setToken(readStringConfig(cnt, ConfigKeys.token));
        } catch (Exception e) {
            showError(e);
        }
    }

    @Override
    protected void onRestart() {
        super.onRestart();

        if (ActivityStart.workData.getCurrentActivity().contains("ActivityAuth")) {
            finishAffinity();
        }

        checkSecuredActivity(this);
    }
}
