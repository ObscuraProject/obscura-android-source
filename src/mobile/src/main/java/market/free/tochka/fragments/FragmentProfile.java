package market.free.tochka.fragments;

import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.StrictMode;
import android.text.InputType;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.google.android.material.snackbar.Snackbar;

import market.free.tochka.activity.ActivityProfile;
import market.free.tochka.activity.ActivityProfilePGP;
import market.free.tochka.activity.ActivityProfileSaveText;
import market.free.tochka.activity.ActivityStart;
import market.free.tochka.config.Config;
import market.free.tochka.R;
import market.free.tochka.tools.Theming;

import static market.free.tochka.tools.Validation.validateBitcoinAddress;
import static market.free.tochka.tools.Debug.log;
import static market.free.tochka.tools.Validation.validateEthereumAddress;
import static market.free.tochka.tools.FileSystem.readIntConfig;
import static market.free.tochka.tools.FileSystem.readStringConfig;
import static market.free.tochka.tools.FileSystem.writeIntConfig;
import static market.free.tochka.tools.FileSystem.writeStringConfig;
import static market.free.tochka.tools.UIHelper.findViews;

/**
 * Fragment profile.
 */
public class FragmentProfile extends Fragment {
    public static final String ARG_PAGE = "ARG_PAGE";
    public int mPage;

    /**
     * New instance fragment profile.
     *
     * @param page the page
     * @return the fragment profile
     */
    public static FragmentProfile newInstance(int page) {
        Bundle args = new Bundle();
        args.putInt(ARG_PAGE, page);
        FragmentProfile fragment = new FragmentProfile();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mPage = getArguments().getInt(ARG_PAGE);
        }
    }

    private View createPage1(@NonNull LayoutInflater inflater, final ViewGroup container, Integer page){
        final View view = inflater.inflate(R.layout.tab_profile_profile, container, false);
        findViews(view, container.getContext());
        setAlert(view,getContext(),R.id.profileStatusButton,"profileStatusButton",2,"description",page,false);
        setAlert(view,getContext(),R.id.profileDescriptionButton,"profileDescriptionButton",2,"long_description",page,false);
        setAlert(view,getContext(),R.id.profileAvatarButton,"profileAvatarButton",4,"avatar_image",page,false);
        setAlert(view,getContext(),R.id.profilePasswprdButton,"profilePasswprdButton",0,"pass",page,false);
        setAlert(view,getContext(),R.id.profileTheme,"profileTheme",3,"night",page,false);

        return view;
    }

    private View createPage2(@NonNull LayoutInflater inflater,final ViewGroup container, Integer page){
        final View view = inflater.inflate(R.layout.tab_profile_payments, container, false);
        findViews(view, container.getContext());
        setAlert(view,getContext(),R.id.profileWithdrawBTCButton,"profileWithdrawBTCButton",1,"bitcoin",page,false);
        setAlert(view,getContext(),R.id.profileWithdrawETHButton,"profileWithdrawETHButton",1,"ethereum",page,false);

        return view;
    }

    private View createPage3(@NonNull LayoutInflater inflater,final ViewGroup container, Integer page){
        final View view = inflater.inflate(R.layout.tab_profile_encryption, container, false);
        findViews(view, container.getContext());
        setAlert(view,getContext(),R.id.profilePGPButton,"profilePGPButton",2,"pgp",page,false);

        String pgp = readStringConfig(container.getContext(),"pgp");
        if(pgp.length()>0) {
            LinearLayout profile2FAButtonLine = view.findViewById(R.id.profile2FAButtonLine);
            RelativeLayout profile2FAButton = view.findViewById(R.id.profile2FAButton);
            profile2FAButtonLine.setVisibility(View.VISIBLE);
            profile2FAButton.setVisibility(View.VISIBLE);
            setAlert(view, getContext(), R.id.profile2FAButton, "profile2FAButton", 3, "2fa",page,false);
        }
        setAlert(view,getContext(),R.id.profileMasqueradeButton,"profileMasqueradeButton",3,"mascarade",page,false);
        if(readIntConfig(container.getContext(),"needcalc")==1){
            LinearLayout profileMascaradePassButtonLine = view.findViewById(R.id.profileMasqueradePassLine);
            RelativeLayout profileMascaradePassButton = view.findViewById(R.id.profileMasqueradePassButton);
            profileMascaradePassButtonLine.setVisibility(View.VISIBLE);
            profileMascaradePassButton.setVisibility(View.VISIBLE);
            setAlert(view, getContext(), R.id.profileMasqueradePassButton, "profileMascaradePass", 1, "mascaradePass",page,true);

            LinearLayout profileMascaradeErasePassButtonLine = view.findViewById(R.id.profileMasqueradeErasePassLine);
            RelativeLayout profileMascaradeErasePassButton = view.findViewById(R.id.profileMasqueradeErasePassButton);
            profileMascaradeErasePassButtonLine.setVisibility(View.VISIBLE);
            profileMascaradeErasePassButton.setVisibility(View.VISIBLE);
            setAlert(view, getContext(), R.id.profileMasqueradeErasePassButton, "profileMascaradePassErase", 1, "mascaradePassErase",page,true);
        }

        return view;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,final ViewGroup container,
                                       Bundle savedInstanceState) {

        switch (mPage){
            case 1:
                return createPage1(inflater,container,mPage);
            case 2:
                return createPage2(inflater,container,mPage);
            case 3:
                return createPage3(inflater,container,mPage);
        }

        return null;
    }

    /**
     * Set alert.
     *
     * @param fr        the fr
     * @param cnt       the cnt
     * @param rlid      the rlid
     * @param name      the name
     * @param type      the type
     * @param namep     the namep
     * @param page      the page
     * @param typeInput the type input
     */
    public static void setAlert(View fr, final Context cnt, Integer rlid, final String name, final Integer type, final String namep, final Integer page, final boolean typeInput){
        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
        StrictMode.setThreadPolicy(policy);

        RelativeLayout rl = fr.findViewById(rlid);
        rl.setOnClickListener(v -> {
            final AlertDialog.Builder alert = new AlertDialog.Builder(cnt);
            String title = namep.replace("_"," ");
            title = title.substring(0,1).toUpperCase() + title.substring(1);
            float scale = cnt.getResources().getDisplayMetrics().density;
            int dpAsPixels = (int) (15*scale + 0.5f);
            if(title.equals("Pass"))title = cnt.getString(R.string.profile_main_password);
            alert.setTitle(title);

            final EditText input = new EditText(cnt);
            final EditText input1 = new EditText(cnt);
            final EditText input2 = new EditText(cnt);
            final EditText input3 = new EditText(cnt);
            final Spinner spinner = new Spinner(cnt);
            final Switch widget_switch = new Switch(cnt);

            String s_data = readStringConfig(cnt,"profile_" + namep);

            LinearLayout lnFinish = new LinearLayout(cnt);
            if(type==1 || type==2) {
                LinearLayout.LayoutParams paramsInput = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lnFinish.setOrientation(LinearLayout.VERTICAL);
                lnFinish.setLayoutParams(paramsInput);

                LinearLayout ln = new LinearLayout(cnt);
                LinearLayout.LayoutParams paramsInput1 = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                paramsInput1.setMargins(dpAsPixels,dpAsPixels/3,dpAsPixels,0);
                ln.setLayoutParams(paramsInput1);

                input.setLayoutParams(paramsInput1);
                ln.addView(input);

                if(typeInput){
                    input.setInputType(InputType.TYPE_CLASS_NUMBER);
                }

                lnFinish.addView(ln);

                input.setHint(title);
                if (s_data.length() > 0) {
                    input.setText(s_data);


                }
                if (type == 2) {
                    input.setLines(5);
                    input.setMinLines(5);
                    input.setGravity(Gravity.START | Gravity.TOP);
                }
            }

            if(type==0){
                LinearLayout.LayoutParams paramsInput = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lnFinish.setOrientation(LinearLayout.VERTICAL);
                lnFinish.setLayoutParams(paramsInput);

                LinearLayout ln1 = new LinearLayout(cnt);
                LinearLayout.LayoutParams paramsInput1 = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                paramsInput1.setMargins(dpAsPixels,dpAsPixels/3,dpAsPixels,0);
                ln1.setLayoutParams(paramsInput1);

                input1.setHint(cnt.getString(R.string.profile_main_old_password));
                input1.setLayoutParams(paramsInput1);
                ln1.addView(input1);

                lnFinish.addView(ln1);

                LinearLayout ln2 = new LinearLayout(cnt);
                LinearLayout.LayoutParams paramsInput2 = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                paramsInput2.setMargins(dpAsPixels,dpAsPixels/3,dpAsPixels,0);
                ln2.setLayoutParams(paramsInput2);

                input2.setHint(cnt.getString(R.string.profile_main_new_password));
                input2.setLayoutParams(paramsInput1);
                ln2.addView(input2);

                lnFinish.addView(ln2);

                LinearLayout ln3 = new LinearLayout(cnt);
                LinearLayout.LayoutParams paramsInput3 = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                paramsInput3.setMargins(dpAsPixels,dpAsPixels/3,dpAsPixels,0);
                ln3.setLayoutParams(paramsInput3);

                input3.setHint(cnt.getString(R.string.profile_main_repeat_password));
                input3.setLayoutParams(paramsInput1);

                input1.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                input2.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                input3.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

                ln3.addView(input3);

                lnFinish.addView(ln3);
            }

            if(type==3){
                LinearLayout.LayoutParams paramsInput = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lnFinish.setOrientation(LinearLayout.VERTICAL);
                lnFinish.setLayoutParams(paramsInput);

                LinearLayout ln1 = new LinearLayout(cnt);
                LinearLayout.LayoutParams paramsInput1 = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                paramsInput1.setMargins(dpAsPixels,dpAsPixels,dpAsPixels,0);
                ln1.setLayoutParams(paramsInput1);

                int flag = 0;
                switch (namep) {
                    case "mascarade":
                        flag = readIntConfig(cnt,"needcalc");
                        if (flag>0) {
                            widget_switch.setChecked(true);
                        }
                        break;
                    case "night":
                        flag = readIntConfig(cnt,"night");
                        if (flag>0) {
                            widget_switch.setChecked(true);
                        }
                        break;

                }
                //ArrayList<String> spinnerArray = new ArrayList<String>();
                //spinnerArray.add("yes");
                //spinnerArray.add("no");

                //ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(cnt, android.R.layout.simple_spinner_dropdown_item, spinnerArray);
                //spinner.setAdapter(spinnerArrayAdapter);
                //ln1.addView(spinner);
                ln1.addView(widget_switch);

                lnFinish.addView(ln1);
            }


            alert.setPositiveButton(cnt.getText(R.string.profile_main_dialog_ok), (dialog, whichButton) -> {
//                            Toast.makeText(cnt, value,
//                                    Toast.LENGTH_SHORT).show();
//                            Tools.writeStringConfig(cnt, name, value);
                if (type == 1 || type == 2) {
                    String value = input.getText().toString().trim();
                    boolean valid = true;
                    if (namep.equals("bitcoin") && !validateBitcoinAddress(value)) valid = false;
                    if (namep.equals("ethereum") && !validateEthereumAddress(value)) valid = false;

                    if (valid) {
                        try {
                            if(ActivityStart.APIClient.saveSettings(namep, value)){
                                writeStringConfig(cnt, "profile_" + namep, value);
                            }
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    } else {
                        Toast.makeText(cnt, cnt.getText(R.string.profile_main_password_not_correct), Toast.LENGTH_LONG).show();
                    }

                    if(namep.equals("mascaradePass") || namep.equals("mascaradePassErase")){
                        writeStringConfig(cnt,"profile_"+namep,value);
                    }
                }
                if (type == 0) {
                    String value1 = input1.getText().toString().trim();
                    String value2 = input2.getText().toString().trim();
                    String value3 = input3.getText().toString().trim();
                    if (value2.equals(value3) && value2.length()>0 && value1.length()>0) {
                        try {
                            if(ActivityStart.APIClient.saveSettings(namep, value1 + "|||" + value2)){}
                        }catch (Exception e){
                            e.printStackTrace();
                            View parentLayout = fr.getRootView().findViewById(android.R.id.content);
                            Snackbar.make(parentLayout, "Not valid data, check field", Snackbar.LENGTH_LONG).show();
                        }
                    } else {
                        Toast.makeText(cnt, cnt.getText(R.string.profile_main_password_not_equals), Toast.LENGTH_LONG).show();
                    }
                }
                if (type == 3 && namep.equals("mascarade")) {
                    //if(spinner.getSelectedItem().toString().equals("no")){
                    if (!widget_switch.isChecked()) {
                        writeIntConfig(cnt, "needcalc", 0);
                        cnt.getPackageManager().setComponentEnabledSetting(
                                new ComponentName("market.free.tochka", "market.free.tochka.Activity.ActivityCalc"),
                                PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP);

                        cnt.getPackageManager().setComponentEnabledSetting(
                                new ComponentName("market.free.tochka", "market.free.tochka.Activity.ActivityCalcFake"),
                                PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP);
                        Toast.makeText(cnt, "PLEASE RESTART APP!", Toast.LENGTH_LONG).show();
                    } else {
                        writeIntConfig(cnt, "needcalc", 1);
                        cnt.getPackageManager().setComponentEnabledSetting(
                                new ComponentName("market.free.tochka", "market.free.tochka.Activity.ActivityCalc"),
                                PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP);

                        cnt.getPackageManager().setComponentEnabledSetting(
                                new ComponentName("market.free.tochka", "market.free.tochka.Activity.ActivityCalcFake"),
                                PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP);
                        Toast.makeText(cnt, "Default pass " + Config.startResult + ", SOS password " + Config.endResult + ". PLEASE RESTART APP!", Toast.LENGTH_LONG).show();
                    }
                }
                if (type == 3 && namep.equals("night")) {
                    if (!widget_switch.isChecked()) {
                        Theming.switchNightMode(cnt);
                    } else {
                        Theming.switchNightMode(cnt);
                    }
                }
                Intent intent = new Intent(cnt, ActivityProfile.class);
                Bundle mBundle = new Bundle();
                mBundle.putInt("tpage", page - 1);
                intent.putExtras(mBundle);
                cnt.startActivity(intent);
            });

            alert.setNegativeButton(cnt.getText(R.string.profile_main_dialog_cancel),
                    (dialog, whichButton) -> dialog.cancel());

            alert.setView(lnFinish);

            AlertDialog al = alert.create();
            al.setOnShowListener((DialogInterface dialog) -> {
                    log("alert show");
                    Button positiveButton = ((AlertDialog) dialog).getButton(AlertDialog.BUTTON_POSITIVE);
                    positiveButton.setText("SAVE");
                    positiveButton.setTextColor(((AlertDialog) dialog).getContext().getResources().getColor(R.color.black));

                    Button negativeButton = ((AlertDialog) dialog).getButton(AlertDialog.BUTTON_NEGATIVE);
                    negativeButton.setTextColor(((AlertDialog) dialog).getContext().getResources().getColor(R.color.black));
            });

            switch (namep){
                case "description":
                case "long_description":
                    Intent intent = new Intent(cnt, ActivityProfileSaveText.class);
                    Bundle mBundle = new Bundle();
                    mBundle.putString("title", title);
                    mBundle.putString("field","profile_"+namep);
                    intent.putExtras(mBundle);
                    cnt.startActivity(intent);
                    break;
                case "pgp":
                    cnt.startActivity(new Intent(cnt, ActivityProfilePGP.class));
                    break;
                default:
                    al.show();
            }
        });

    }

}