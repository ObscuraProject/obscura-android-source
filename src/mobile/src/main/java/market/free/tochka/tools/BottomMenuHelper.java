package market.free.tochka.tools;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.view.MotionEvent;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import market.free.tochka.activity.ActivityPayments;
import market.free.tochka.activity.ActivitySearchForm;
import market.free.tochka.activity.ActivitySerp;
import market.free.tochka.activity.ActivityStart;
import market.free.tochka.activity.ActivityStores;
import market.free.tochka.activity.ActivityWallet;
import market.free.tochka.R;

import static market.free.tochka.tools.Strings.capitalizeFirstLetter;
import static market.free.tochka.tools.Theming.isNightModeEnabled;
import static market.free.tochka.tools.UIHelper.getResId;
import static market.free.tochka.tools.UserPersistentStorage.getFinalBalance;

/**
 * Menu class helper. For init down menu items.
 */
public class BottomMenuHelper {
    /**
     * Setup menu bottom. Initialization, add click event, and theme.
     */
    public static void setupMenuBottom(final AppCompatActivity act, String category) {
        setupMenuBottomOne(act, category, act.getString(R.string.menu_search), R.id.menuBackgroundSearch, ActivitySearchForm.class, null);
        setupMenuBottomOne(act, category, act.getString(R.string.menu_stores), R.id.menuBackgroundStores, ActivityStores.class, null);
        Bundle mBundle = new Bundle();
        mBundle.putString("type", "deals");
        setupMenuBottomOne(act, category, act.getString(R.string.menu_deals), R.id.menuBackgroundDeals, ActivitySerp.class, mBundle);
        setupMenuBottomOne(act, category, act.getString(R.string.menu_wallet), R.id.menuBackgroundWallet, ActivityWallet.class, null);
        setupMenuBottomOne(act, category, act.getString(R.string.menu_payments), R.id.menuBackgroundPayments, ActivityPayments.class, null);

        TextView balance_widget = act.findViewById(R.id.menu_bottom_wallet_data);
        balance_widget.setText(getFinalBalance(act) + " $");

        TextView payment_widget = act.findViewById(R.id.menu_bottom_payment_data);
        final Handler timerHandler = new Handler();
        Runnable updater = new Runnable() {
            @Override
            public void run() {
                payment_widget.setText(ActivityStart.workData.notification != null ? ActivityStart.workData.notification.getNew_transaction_messages() + "/" + ActivityStart.workData.notification.getNew_transactions() : "0/0");
                timerHandler.postDelayed(this, 5000);
            }
        };
        timerHandler.post(updater);
    }

    /**
     * helper for setupMenuBottom, add click event on button
     */
    private static void setupMenuBottomOne(final AppCompatActivity act, String category, String categoryCur, Integer id, Class acc, Bundle bundle) {
        RelativeLayout rl = act.findViewById(id);
        rl.setOnClickListener(v -> {
            Intent intentApp = new Intent(act, acc);
            if (bundle != null) {
                intentApp.putExtras(bundle);
            }
            act.startActivity(intentApp);
            //act.finishAffinity();
            act.overridePendingTransition(R.anim.fadeout, R.anim.fadein);//runFadeInAnimation(act,R.id.drawer_layout,false);
        });

        if (!category.equals(categoryCur))
            rl.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        int colorFrom;
                        int colorTo;
                        if (isNightModeEnabled(act.getApplicationContext())) {
                            colorFrom = act.getResources().getColor(R.color.night_grey);
                            colorTo = act.getResources().getColor(R.color.black);
                        } else {
                            colorFrom = act.getResources().getColor(R.color.white);
                            colorTo = act.getResources().getColor(R.color.grey);
                        }
                        ValueAnimator colorAnimation = ValueAnimator.ofObject(new ArgbEvaluator(), colorFrom, colorTo);
                        colorAnimation.setDuration(1000);
                        colorAnimation.addUpdateListener(animator -> {
                            rl.setBackgroundColor((int) animator.getAnimatedValue());
                            //payments.setBackgroundResource(R.color.grey);
                        });
                        colorAnimation.addListener(new AnimatorListenerAdapter() {
                            @Override
                            public void onAnimationEnd(Animator animation) {
                                super.onAnimationEnd(animation);
                                rl.setBackgroundColor(colorFrom);
                            }
                        });
                        colorAnimation.start();
                    } else {
                        rl.setBackgroundResource(0);
                    }
                    return false;
                }
            });
    }

    /**
     * Menu bottom set active.
     */
    public static void menuBottomSetActive(final AppCompatActivity act, String category) {
        try {
            Integer idBackground = getResId("menuBackground" + capitalizeFirstLetter(category), R.id.class);
            Integer idText = getResId("menuText" + capitalizeFirstLetter(category), R.id.class);

            RelativeLayout rl = act.findViewById(idBackground);
            TextView tv = act.findViewById(idText);

            //rl.setBackgroundResource(R.color.grey);
            tv.setTypeface(tv.getTypeface(), Typeface.BOLD);
            tv.setVisibility(View.VISIBLE);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Init bottom menu. Main initialization from activity, who use other functions. Category is active button.
     */
    public static void initBottomMenu(final AppCompatActivity act, String category) {
        setupMenuBottom(act, category);
        if (!category.equals(""))
            menuBottomSetActive(act, category);
    }

}
