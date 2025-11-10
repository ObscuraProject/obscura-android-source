package market.free.tochka.tools;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.text.Html;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.stfalcon.chatkit.messages.MessageInput;
import com.stfalcon.chatkit.messages.MessagesList;

import market.free.tochka.R;

import static market.free.tochka.tools.FileSystem.readIntConfig;
import static market.free.tochka.tools.FileSystem.writeIntConfig;

public class Theming {

    /**
     * Apply theme to application
     * Sequential try-except pattern used because restyling might fail at some point
     */
    public static void applyTheme(final AppCompatActivity act1, final View act2, Context cnt) {
        View act;
        if (act1 == null) {
            act = act2;
        } else {
            act = act1.findViewById(android.R.id.content);
        }

        if (isNightModeEnabled(cnt)) {
            try {
                LinearLayout menuBottom = act.findViewById(R.id.menuLayout);
                menuBottom.setBackgroundResource(R.color.night_grey);
                LinearLayout menuLayoutLine = act.findViewById(R.id.menuLayoutLine);
                menuLayoutLine.setBackgroundResource(R.color.black);
            } catch (Exception ignored) {

            }
            try {
                LinearLayout loginformstart = act.findViewById(R.id.loginformstart);
                loginformstart.setBackgroundResource(R.drawable.layout_bg_start_login_reg_night);
            } catch (Exception ignored) {

            }
            try {
                DrawerLayout drawer_layout = act.findViewById(R.id.drawer_layout);
                drawer_layout.setBackgroundResource(R.color.dark_grey_background);
            } catch (Exception ignored) {

            }
            try {
                NavigationView navigationView = act.findViewById(R.id.nav_view);
                navigationView.setBackgroundColor(cnt.getResources().getColor(R.color.dark_gray));
            } catch (Exception ignored) {

            }
            try {
                View someView = act.findViewById(R.id.screen);
                View root = someView.getRootView();
                root.setBackgroundColor(cnt.getResources().getColor(R.color.dark_grey_background));
            } catch (Exception ignored) {

            }

            try {
                RelativeLayout linlaHeaderProgress = act.findViewById(R.id.linlaHeaderProgress);
                linlaHeaderProgress.setBackgroundResource(R.color.dark_grey_background);
            } catch (Exception ignored) {

            }
            try {
                RelativeLayout defaultBackgroundRelative = act.findViewById(R.id.defaultBackgroundRelative);
                defaultBackgroundRelative.setBackgroundResource(R.color.dark_grey_background);
            } catch (Exception ignored) {

            }

            try {
                RelativeLayout storeItemBackground = act.findViewById(R.id.storeItemBackground);
                storeItemBackground.setBackgroundResource(R.color.dark_grey_background);

                LinearLayout vendorContextLinearLayout = act.findViewById(R.id.vendorContextLinearLayoutMain);
                vendorContextLinearLayout.setBackgroundResource(R.color.dark_grey_background);

                LinearLayout vendorContextLinearLayout2 = act.findViewById(R.id.vendorContextLinearLayoutMain2);
                vendorContextLinearLayout2.setBackgroundResource(R.color.dark_grey_background);
            } catch (Exception ignored) {

            }

            Integer[] linearIdsRectShapeNight = {R.id.vendorContextLinearLayoutMain3, R.id.paymentFieldsBackground, R.id.paymetBackgroundButtom, R.id.purshaseBackgroundImageFinal,R.id.purshaseBackgroundImageFinal1};
            for (Integer integer1 : linearIdsRectShapeNight) {
                try {
                    LinearLayout vendorContextLinearLayoutMain3 = act.findViewById(integer1);
                    int pL = vendorContextLinearLayoutMain3.getPaddingLeft();
                    int pT = vendorContextLinearLayoutMain3.getPaddingTop();
                    int pR = vendorContextLinearLayoutMain3.getPaddingRight();
                    int pB = vendorContextLinearLayoutMain3.getPaddingBottom();
                    vendorContextLinearLayoutMain3.setBackgroundResource(R.drawable.rounded_rect_shape_night);
                    vendorContextLinearLayoutMain3.setPadding(pL, pT, pR, pB);
                } catch (Exception ignored) {

                }
            }

            Integer[] linearIdsDarkGreyBackground = {R.id.ticketBackground, R.id.tab_payment_background, R.id.backgroundMain};
            for (Integer element : linearIdsDarkGreyBackground) {
                try {
                    LinearLayout ticketBackground = act.findViewById(element);
                    int pL = ticketBackground.getPaddingLeft();
                    int pT = ticketBackground.getPaddingTop();
                    int pR = ticketBackground.getPaddingRight();
                    int pB = ticketBackground.getPaddingBottom();
                    ticketBackground.setBackgroundColor(cnt.getResources().getColor(R.color.dark_grey_background));
                    ticketBackground.setPadding(pL, pT, pR, pB);
                } catch (Exception ignored) {

                }
            }

            Integer[] relativeIdsDargGreyBackground = {R.id.backgroundMain};
            for (Integer item : relativeIdsDargGreyBackground) {
                try {
                    RelativeLayout ticketBackground = act.findViewById(item);
                    int pL = ticketBackground.getPaddingLeft();
                    int pT = ticketBackground.getPaddingTop();
                    int pR = ticketBackground.getPaddingRight();
                    int pB = ticketBackground.getPaddingBottom();
                    ticketBackground.setBackgroundColor(cnt.getResources().getColor(R.color.dark_grey_background));
                    ticketBackground.setPadding(pL, pT, pR, pB);
                } catch (Exception ignored) {

                }
            }

            try {
                LinearLayout shopItemBackground = act.findViewById(R.id.walletBackgroundSend);
                int pL = shopItemBackground.getPaddingLeft();
                int pT = shopItemBackground.getPaddingTop();
                int pR = shopItemBackground.getPaddingRight();
                int pB = shopItemBackground.getPaddingBottom();
                shopItemBackground.setBackgroundColor(cnt.getResources().getColor(R.color.night_grey));
                shopItemBackground.setPadding(pL, pT, pR, pB);
            } catch (Exception ignored) {

            }

            try {
                TabLayout tabLayout = act.findViewById(R.id.sliding_tabs);
                tabLayout.setBackgroundDrawable(new ColorDrawable(cnt.getResources().getColor(R.color.basicGreenColor)));
                tabLayout.setTabTextColors(cnt.getResources().getColor(R.color.white), cnt.getResources().getColor(R.color.white));
            } catch (Exception ignored) {

            }
            try {
                ViewPager viewpager = act.findViewById(R.id.viewpager);
                viewpager.setBackgroundResource(R.color.dark_grey_background);
            } catch (Exception ignored) {

            }

            try {
                LinearLayout walletBacgroundQR = act.findViewById(R.id.walletBacgroundQR);
                int pL = walletBacgroundQR.getPaddingLeft();
                int pT = walletBacgroundQR.getPaddingTop();
                int pR = walletBacgroundQR.getPaddingRight();
                int pB = walletBacgroundQR.getPaddingBottom();
                walletBacgroundQR.setBackgroundResource(R.drawable.rounded_rect_shape_night);
                walletBacgroundQR.setPadding(pL, pT, pR, pB);
            } catch (Exception ignored) {

            }

            try {
                int[][] states = new int[][]{
                        new int[]{android.R.attr.state_enabled}, // enabled
                        new int[]{-android.R.attr.state_enabled}, // disabled
                        new int[]{-android.R.attr.state_checked}, // unchecked
                        new int[]{android.R.attr.state_pressed}  // pressed
                };

                int[] colors = new int[]{
                        Color.WHITE,
                        Color.WHITE,
                        Color.WHITE,
                        Color.WHITE
                };

                ColorStateList myList = new ColorStateList(states, colors);

                NavigationView nav_view = act.findViewById(R.id.nav_view);
                nav_view.setItemTextColor(myList);
                nav_view.setItemIconTintList(myList);

                Menu menu = nav_view.getMenu();
                for (int i = 0; i < menu.size(); i++) {
                    menu.getItem(i).setTitle(Html.fromHtml("<font color='#ffffff'>" + menu.getItem(i).getTitle() + "</font>"));
                }
            } catch (Exception ignored) {

            }

            Integer[] linearIdsWhiteNight = {R.id.storeItemBackgroundButton, R.id.walletBackgroundFirst, R.id.purshcaseBackgroundButtonNext1};
            for (Integer value : linearIdsWhiteNight) {
                try {
                    LinearLayout storeItemBackgroudButtom = act.findViewById(value);
                    int pL = storeItemBackgroudButtom.getPaddingLeft();
                    int pT = storeItemBackgroudButtom.getPaddingTop();
                    int pR = storeItemBackgroudButtom.getPaddingRight();
                    int pB = storeItemBackgroudButtom.getPaddingBottom();
                    storeItemBackgroudButtom.setBackgroundResource(R.drawable.rounded_layout_white_night);
                    storeItemBackgroudButtom.setPadding(pL, pT, pR, pB);
                } catch (Exception ignored) {

                }
            }

            Integer[] relativeIdsRoundedWhiteNigh = {R.id.spinnerDefaultShipment, R.id.spinnerDefaultPackage};
            for (Integer integer : relativeIdsRoundedWhiteNigh) {
                try {
                    RelativeLayout spinnerDefaultShipment = act.findViewById(integer);
                    int pL = spinnerDefaultShipment.getPaddingLeft();
                    int pT = spinnerDefaultShipment.getPaddingTop();
                    int pR = spinnerDefaultShipment.getPaddingRight();
                    int pB = spinnerDefaultShipment.getPaddingBottom();
                    spinnerDefaultShipment.setBackgroundResource(R.drawable.rounded_layout_white_night);
                    spinnerDefaultShipment.setPadding(pL, pT, pR, pB);
                } catch (Exception ignored) {

                }
            }

            Integer[] imagesIds = {R.id.menu_market, R.id.menu_deals, R.id.menu_payments, R.id.menu_stores, R.id.menu_wallet};
            for (Integer imagesId : imagesIds) {
                try {
                    ImageView menu = act.findViewById(imagesId);
                    menu.setColorFilter(Color.WHITE);
                } catch (Exception ignored) {

                }
            }

            try {
                ViewGroup viewGroup;
                if(act1!=null) {
                    viewGroup = (ViewGroup) ((ViewGroup) act.findViewById(android.R.id.content)).getChildAt(0);
                    UIHelper.findViews(viewGroup, cnt);
                }else{
                    UIHelper.findViews(act2, cnt);
                }
            } catch (Exception ignored) {

            }

            try {
                MessagesList mList = act.findViewById(R.id.messagesList);
                mList.setBackgroundColor(act.getResources().getColor(R.color.dark_grey_background));
            } catch (Exception ignored) {

            }

            try {
                MessageInput mInput = act.findViewById(R.id.chatInput);
                mInput.setBackgroundColor(act.getResources().getColor(R.color.night_grey));
            } catch (Exception ignored) {

            }
            try {
                TextView chatSendMessage = act.findViewById(R.id.chatSendMessage);
                chatSendMessage.setBackgroundColor(act.getResources().getColor(R.color.dark_grey_background));
            } catch (Exception ignored) {

            }

            //exception

            try {
                TextView fastcategory = act.findViewById(R.id.fastcategory);
                fastcategory.setTextColor(cnt.getResources().getColor(R.color.black));
            } catch (Exception ignored) {

            }
            try {
                TextView store_item_category = act.findViewById(R.id.store_item_category);
                store_item_category.setTextColor(cnt.getResources().getColor(R.color.black));
            } catch (Exception ignored) {

            }

        }
    }

    /**
     * Switch night mode.
     *
     * @param cnt the cnt
     */
    public static void switchNightMode(Context cnt){
        if(readIntConfig(cnt,"night")==0){
            writeIntConfig(cnt,"night",1);
        }else{
            writeIntConfig(cnt,"night",0);
        }
    }

    /**
     * Check is night theme current.
     *
     * @param cnt the cnt
     * @return the boolean
     */
    public static boolean isNightModeEnabled(Context cnt){
        return readIntConfig(cnt, "night") != 0;
    }
}
