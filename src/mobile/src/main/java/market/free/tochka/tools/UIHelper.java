package market.free.tochka.tools;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Handler;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import com.journeyapps.barcodescanner.BarcodeEncoder;

import java.lang.reflect.Field;
import java.util.EnumMap;
import java.util.Map;

import market.free.tochka.activity.ActivityCalc;
import market.free.tochka.activity.ActivityHelp;
import market.free.tochka.activity.ActivityPMList;
import market.free.tochka.activity.ActivityProfile;
import market.free.tochka.activity.ActivityStart;
import market.free.tochka.activity.ActivityStore;
import market.free.tochka.activity.ActivityStoreItemEdit;
import market.free.tochka.activity.ActivityTicketsList;
import market.free.tochka.activity.ActivityVerifyAccount;
import market.free.tochka.config.Config;
import market.free.tochka.config.ConfigKeys;
import market.free.tochka.helpers.KeyboardUtils;
import market.free.tochka.R;

import static market.free.tochka.config.Config.devVersion;
import static market.free.tochka.tools.ApplicationUpdate.getInstalledAppVersion;
import static market.free.tochka.tools.FileSystem.readIntConfig;
import static market.free.tochka.tools.Theming.isNightModeEnabled;

/**
 * UI Helper class
 * Contains various methods to manipulate user interface
 */
public class UIHelper {

    /**
     * Setup tap events associated with left menu
     */
    public static void setMenuClick(Context cnt, AppCompatActivity act, MenuItem item) {
        Intent intentApp = null;
        int id = item.getItemId();

        if (id == R.id.nav_pmlist) {
            intentApp = new Intent(act, ActivityPMList.class);
        }
        if (id == R.id.nav_help) {
            intentApp = new Intent(act, ActivityHelp.class);
        }
        if (id == R.id.nav_tickets) {
            intentApp = new Intent(act, ActivityTicketsList.class);
        }
        if (id == R.id.nav_vendor_verify) {
            intentApp = new Intent(act, ActivityVerifyAccount.class);
        }
        if (id == R.id.nav_vendor_add_new_item) {
            intentApp = new Intent(act, ActivityStoreItemEdit.class);
            Bundle bundle = new Bundle();
            bundle.putString("type", "new");
            intentApp.putExtras(bundle);
        }
        if (id == R.id.nav_vendor_shop) {
            Intent intent = new Intent(cnt, ActivityStore.class);
            Bundle bundle = new Bundle();
            bundle.putString("store_name", ActivityStart.workData.getLogin());
            intent.putExtras(bundle);
        }
        if (id == R.id.nav_settings) {
            intentApp = new Intent(act, ActivityProfile.class);
        }
        if (id == R.id.nav_logout) {
            cnt.getSharedPreferences(Config.configFile, 0).edit().clear().apply();
            intentApp = new Intent(act, ActivityCalc.class);
            intentApp.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
            intentApp.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            intentApp.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            act.startActivity(intentApp);
            act.finish();
        }

        act.startActivity(intentApp);

        DrawerLayout drawer = act.findViewById(R.id.drawer_layout);
        drawer.closeDrawer(GravityCompat.START);
    }

    /**
     * APIMobileAppResponse header menu to display avatar and mobile app version
     *
     * @param activity
     * @param headerView
     */
    public static void updateHeaderMenu(final AppCompatActivity activity, View headerView) {
        String user = ActivityStart.workData.getLogin();
        ImageView avatar = headerView.findViewById(R.id.imageViewAvatarMenu);
        Bitmap bmAvatar = ActivityStart.workData.getAvatar();
        if (bmAvatar != null) {
            avatar.setImageBitmap(bmAvatar);
            Bitmap blur = Images.fastBlur(bmAvatar, 1, 3);
            ImageView backgroundAvatar = headerView.findViewById(R.id.backgroundAvatar);
            backgroundAvatar.setImageBitmap(blur);
        }

        // When user clicks on avatar they get on Profile
        avatar.setOnClickListener(v -> {
            Intent intentApp = new Intent(activity, ActivityProfile.class);
            activity.startActivity(intentApp);
        });

        TextView tvUsername = headerView.findViewById(R.id.textNameMenu);
        tvUsername.setText("@" + user);

        TextView tvMobileAppVersion = headerView.findViewById(R.id.textNickMenu);
        tvMobileAppVersion.setText("Mobile app v" + (getInstalledAppVersion(activity.getApplicationContext())));
    }


    /**
     * Setup drawer. Init drawer menu with permissions and theme.
     */
    public static void setupDrawer(final Context cnt, final AppCompatActivity act) {
        Toolbar toolbar = act.findViewById(R.id.toolbar);
        act.setSupportActionBar(toolbar);

        DrawerLayout drawer = act.findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                act, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();

        NavigationView navigationView = act.findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(menuItem -> {
            setMenuClick(cnt, act, menuItem);
            return true;
        });

        Menu menu = navigationView.getMenu();
        if (ActivityStart.workData.getVendor()) {
            MenuItem target = menu.findItem(R.id.nav_vendor_group);
            target.setVisible(true);
        }
        // TODO fix show verify link
        if (!ActivityStart.workData.getShopNeedVerification()) {
            MenuItem target = menu.findItem(R.id.nav_vendor_verify);
            target.setVisible(false);
        }

        TextView view = (TextView) navigationView.getMenu().findItem(R.id.nav_pmlist).getActionView();
        view.setText(ActivityStart.workData.notification != null ? ActivityStart.workData.notification.getNew_private_messages() : "0");
        final Handler timerHandler = new Handler();
        Runnable updater = new Runnable() {
            @Override
            public void run() {
                view.setText(ActivityStart.workData.notification != null ? ActivityStart.workData.notification.getNew_private_messages() : "0");
                timerHandler.postDelayed(this, 5000);
            }
        };
        timerHandler.post(updater);

        View headerView = navigationView.getHeaderView(0);
        updateHeaderMenu(act, headerView);
        //updateBalanceMenu(cnt,act);
    }

    /**
     * Displays QR-Code on activity's image
     */
    public static void displayCryptoAddressQRCode(View activity, String address, int width, Integer qrCodeId) {
        try {
            MultiFormatWriter multiFormatWriter = new MultiFormatWriter();
            Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.MARGIN, 0);
            BitMatrix bitMatrix = multiFormatWriter.encode(address, BarcodeFormat.QR_CODE, width, width, hints);
            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            Bitmap bitmap = barcodeEncoder.createBitmap(bitMatrix);
            ImageView imageViewQrCode = activity.findViewById(qrCodeId);
            imageViewQrCode.setImageBitmap(bitmap);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    /**
     * Add keyboard listener. Disable keyboard on any activity on change it.
     */
    public static void addKeyboardListener(final AppCompatActivity act, Integer id) {
        KeyboardUtils.addKeyboardToggleListener(act, isVisible -> {
            if (id > 0) {
                View curView = act.findViewById(id);
                ViewGroup.MarginLayoutParams marginParams = new ViewGroup.MarginLayoutParams(curView.getLayoutParams());
                RelativeLayout rlMenu = act.findViewById(R.id.menuMainContainer);
                if (isVisible) {
                    marginParams.setMargins(marginParams.leftMargin, marginParams.topMargin, marginParams.rightMargin, 0);
                    rlMenu.setVisibility(View.GONE);
                } else {
                    marginParams.setMargins(marginParams.leftMargin, marginParams.topMargin, marginParams.rightMargin, Math.round(Images.pxFromDp(act, 50)));
                    rlMenu.setVisibility(View.VISIBLE);
                }
                RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(marginParams);
                curView.setLayoutParams(layoutParams);
            }
        });
    }


    /**
     * Checks if application is run on tablet
     */
    public static boolean isTablet(Context context) {
        return (context.getResources().getConfiguration().screenLayout
                & Configuration.SCREENLAYOUT_SIZE_MASK)
                >= Configuration.SCREENLAYOUT_SIZE_LARGE;
    }


    /**
     * Find contol elements in View
     */
    public static void findViews(View v, Context cnt) {
        if (isNightModeEnabled(cnt)) {
            try {
                 if (v instanceof ViewGroup) {
                    try {
                        if (v.getClass().toString().contains("Spinner")) {
                            Spinner shopItemBackground = (Spinner) v;
                            int pL = shopItemBackground.getPaddingLeft();
                            int pT = shopItemBackground.getPaddingTop();
                            int pR = shopItemBackground.getPaddingRight();
                            int pB = shopItemBackground.getPaddingBottom();
                            shopItemBackground.setBackgroundResource(R.drawable.rounded_textedit_input_grey_night);
                            shopItemBackground.setPadding(pL, pT, pR, pB);
                        }
                    } catch (Exception ignored) {

                    }
                    try {
                        if (v.getClass().toString().contains("RecyclerView")) {
                            v.setBackgroundResource(R.color.dark_grey_background);
                        }
                    } catch (Exception ignored) {

                    }
                    try {
                        if (v.getClass().toString().contains("ListView")) {
                            v.setBackgroundResource(R.color.dark_grey_background);
                        }
                    } catch (Exception ignored) {

                    }
                    try {
                        if (v.getClass().toString().contains("GridView")) {
                            v.setBackgroundResource(R.color.dark_grey_background);
                        }
                    } catch (Exception ignored) {

                    }

                    ViewGroup vg = (ViewGroup) v;
                    for (int i = 0; i < vg.getChildCount(); i++) {
                        View child = vg.getChildAt(i);
                        // recursively call this method
                        findViews(child, cnt);
                    }
                } else if (v instanceof TextView) {

                    if (getViewId(v).contains("fastcategory") || getViewId(v).contains("store_item_category")) {
                        try {
                            TextView shopItemBackground = (TextView) v;
                            int pL = shopItemBackground.getPaddingLeft();
                            int pT = shopItemBackground.getPaddingTop();
                            int pR = shopItemBackground.getPaddingRight();
                            int pB = shopItemBackground.getPaddingBottom();
                            shopItemBackground.setBackgroundResource(R.drawable.rounded_textedit_input_grey_night);
                            shopItemBackground.setPadding(pL, pT, pR, pB);
                        } catch (Exception ignored) {

                        }
                    }
                    //do whatever you want ...
                    //if(((TextView) v).getCurrentTextColor()!=cnt.getResources().getColor(R.color.black)) {
                    //log(v.getClass().getName().toString());
                    //log(((TextView) v).getText().toString());
                    if (!v.getClass().toString().contains("EditText") &&
                            !v.getClass().toString().contains("AppCompatAutoCompleteTextView")) {
                        //if(((TextView) v).getText().toString().length()>0) {
                        if (!((TextView) v).getText().toString().equals("✓") &&
                                !((TextView) v).getText().toString().equals("1") &&
                                !((TextView) v).getText().toString().equals("2") &&
                                !((TextView) v).getText().toString().equals("3")) {
                            ((TextView) v).setTextColor(cnt.getResources().getColor(R.color.white));
                        }
                        if (((TextView) v).getText().toString().equals("1") ||
                                ((TextView) v).getText().toString().equals("2") ||
                                ((TextView) v).getText().toString().equals("3")) {
                            ((TextView) v).setTextColor(cnt.getResources().getColor(R.color.black));
                        }
                        if (((TextView) v).getText().toString().equals("✓")) {
                            ((TextView) v).setTextColor(cnt.getResources().getColor(R.color.white));
                        }
                    } else {
                        try {
                            EditText shopItemBackground = (EditText) v;
                            int pL = shopItemBackground.getPaddingLeft();
                            int pT = shopItemBackground.getPaddingTop();
                            int pR = shopItemBackground.getPaddingRight();
                            int pB = shopItemBackground.getPaddingBottom();
                            shopItemBackground.setBackgroundResource(R.drawable.rounded_textedit_input_grey_night);
                            shopItemBackground.setPadding(pL, pT, pR, pB);

                            Field f = TextView.class.getDeclaredField("mCursorDrawableRes");
                            f.setAccessible(true);
                            f.set(v, R.drawable.edit_text_cursor);
                        } catch (Exception ignored) {

                        }
                    }

                    //}

                } else if (v instanceof ImageView) {
                    if (getViewId(v).contains("store_item_photo")) {
                        try {
                            ImageView shopItemBackground = (ImageView) v;
                            int pL = shopItemBackground.getPaddingLeft();
                            int pT = shopItemBackground.getPaddingTop();
                            int pR = shopItemBackground.getPaddingRight();
                            int pB = shopItemBackground.getPaddingBottom();
                            shopItemBackground.setBackgroundResource(R.drawable.rounded_textedit_input_grey_night);
                            shopItemBackground.setPadding(pL, pT, pR, pB);
                        } catch (Exception ignored) {

                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Get view ID
     */
    public static String getViewId(View view) {
        if (view.getId() == View.NO_ID) return "no-id";
        else return view.getResources().getResourceName(view.getId());
    }


    /**
     * Setup non screen shot.
     *
     * @param act the act
     */
    public static void setupNonScreenShot(AppCompatActivity act){
        if(!devVersion) {
            act.getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
        }
    }

    /**
     * Check if app open from android for show security key on calc
     */
    public static void checkSecuredActivity(AppCompatActivity act){
        if(ActivityStart.workData.getCurrentActivity().equals(act.getClass().toString())){
            Intent intentApp = new Intent(act.getApplicationContext(), ActivityCalc.class);
            intentApp.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
            String packageName = act.getPackageName();
            ComponentName componentName;
            if(readIntConfig(act.getApplicationContext(), ConfigKeys.needCalc)==0) {
                componentName = new ComponentName(packageName,
                        packageName + ".activity.ActivityCalc");
            }else {
                componentName = new ComponentName(packageName,
                        packageName + ".activity.ActivityCalcFake");
            }
            intentApp.setComponent(componentName);
            act.startActivity(intentApp);
            act.finishAffinity();
        }
        ActivityStart.workData.setCurrentActivity(act.getClass().toString());
    }

    /**
     * Get for current element, this id. UI helper for search element for theme
     */
    public static int getResId(String resName, Class<?> c) {

        try {
            Field idField = c.getDeclaredField(resName);
            return idField.getInt(idField);
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }
}
