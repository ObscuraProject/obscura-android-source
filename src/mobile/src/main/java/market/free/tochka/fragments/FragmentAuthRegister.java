package market.free.tochka.fragments;

import android.app.Fragment;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Switch;

import com.google.android.material.snackbar.Snackbar;

import market.free.tochka.activity.ActivitySearchForm;
import market.free.tochka.activity.ActivityStart;
import market.free.tochka.helpers.BitmapCaptcha;
import market.free.tochka.models.APIRegistrationResponse;
import market.free.tochka.R;

import static android.content.Context.INPUT_METHOD_SERVICE;
import static market.free.tochka.config.Config.invite_code;
import static market.free.tochka.tools.Debug.log;
import static market.free.tochka.tools.FileSystem.readStringConfig;
import static market.free.tochka.tools.FileSystem.writeStringConfig;
import static market.free.tochka.tools.Images.addRoundedCorners;
import static market.free.tochka.tools.UserPersistentStorage.updateUserInfoAfterAuth;

/**
 * Fragment auth register.
 */
public class FragmentAuthRegister extends Fragment {
    View view;
    Context cnt;

    private EditText mCaptchaView;
    private ImageView imgCaptcha;

    private RelativeLayout mProgressView;
    private LinearLayout loginFormStart;

    private Switch switchUserType;

    Bitmap img;
    String login,password,passowrd2,captcha;
    EditText eLogin,ePass,ePass2;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_auth_register, container, false);
        cnt = container.getContext();

        mProgressView = getActivity().findViewById(R.id.linlaHeaderProgress);
        loginFormStart = getActivity().findViewById(R.id.loginformstart);

        eLogin = view.findViewById(R.id.registerLogin);
        ePass = view.findViewById(R.id.registerPassword);
        ePass2 = view.findViewById(R.id.registerPassword2);

        mCaptchaView = view.findViewById(R.id.captcha_login);
        imgCaptcha = view.findViewById(R.id.imgCapthca);

        switchUserType = view.findViewById(R.id.register_switch_user_type);
        switchUserType.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if(isChecked){
                switchUserType.setText(getText(R.string.register_switch_vendor));
            }else{
                switchUserType.setText(getText(R.string.register_switch_buyer));
            }
        });

        Button bRegister = view.findViewById(R.id.buttonRegister);
        bRegister.setOnClickListener((View view) -> {
            hideSoftKeyboard();
            tryReg();
        });

        new RequestCaptchaAsync().execute();

        return view;
    }

    /**
     * Hide soft keyboard.
     */
    public void hideSoftKeyboard() {
        if(getActivity().getCurrentFocus()!=null) {
            InputMethodManager inputMethodManager = (InputMethodManager) getActivity().getSystemService(INPUT_METHOD_SERVICE);
            inputMethodManager.hideSoftInputFromWindow(getActivity().getCurrentFocus().getWindowToken(), 0);
        }
    }

    /**
     * Function for send register request.
     */
    private void tryReg(){
        login = eLogin.getText().toString();
        password = ePass.getText().toString();
        passowrd2 = ePass2.getText().toString();
        captcha = mCaptchaView.getText().toString();

        if(password.equals(passowrd2) && password.length()>4 && captcha.length()>0 && login.length()>0) {
            loginFormStart.setVisibility(View.GONE);
            mProgressView.setVisibility(View.VISIBLE);
            new RequestAttemptRegisterAsync().execute();
        }else{
            String error = "";
            if(login.length()==0) error = "Please enter login";
            if(captcha.length()==0) error = "please enter captcha";
            if(password.length()==0 || passowrd2.length()==0) error = "Please enter password";
            if(!password.equals(passowrd2)) error = "Passwords do not match";
            if(password.length()<=4) error = "Password length needs to be > 4 chars";
            if(error.length()==0) error = "Check fields";
            View parentLayout = getActivity().findViewById(android.R.id.content);
            Snackbar.make(parentLayout, error, Snackbar.LENGTH_LONG).show();
        }
    }

    /**
     * Request captcha image from server async.
     */
    private class RequestCaptchaAsync extends AsyncTask<Void, Void, Boolean> {

        @Override
        protected Boolean doInBackground(Void... params) {
            try {
                BitmapCaptcha bitmapCaptcha = ActivityStart.APIClient.getCaptcha("register");
                log(bitmapCaptcha.captchaId);
                writeStringConfig(cnt, "captcha_id", bitmapCaptcha.captchaId);
                img = bitmapCaptcha.captcha;
                if(img==null)return false;
            }catch (Exception e){
                e.printStackTrace();
                return false;
            }
            return true;
        }

        @Override
        protected void onPostExecute(Boolean data) {
            if(data) {
                imgCaptcha.setImageBitmap(addRoundedCorners(img,10));
            }else{
                //new RequestCaptchaAsync().execute();
                View parentLayout = getActivity().findViewById(android.R.id.content);
                Snackbar.make(parentLayout, "Error load captcha", Snackbar.LENGTH_LONG).show();
            }
        }

        @Override
        protected void onPreExecute() {}

        @Override
        protected void onProgressUpdate(Void... values) {}
    }

    /**
     * Request to register new user async.
     */
    private class RequestAttemptRegisterAsync extends AsyncTask<Void, Void, Boolean> {

        @Override
        protected Boolean doInBackground(Void... params) {
            try {
                if (tryRegister(cnt,login, password,captcha , switchUserType.getText().toString().toLowerCase())){
                    return updateUserInfoAfterAuth(cnt);
                }else{
                    return false;
                }
            }catch (Exception e){
                e.printStackTrace();
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean data) {
            if (data) {
                Intent intentApp = new Intent(cnt, ActivitySearchForm.class);
                intentApp.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intentApp);
                getActivity().finish();
            }else{
                loginFormStart.setVisibility(View.VISIBLE);
                mProgressView.setVisibility(View.GONE);
                mCaptchaView.setText("");
                imgCaptcha.setImageBitmap(null);

                View parentLayout = getActivity().findViewById(android.R.id.content);
                Snackbar.make(parentLayout, readStringConfig(cnt,"register_last_error"), Snackbar.LENGTH_LONG).show();

                new RequestCaptchaAsync().execute();
            }
        }

        @Override
        protected void onPreExecute() {}

        @Override
        protected void onProgressUpdate(Void... values) {}
    }

    /**
     * Function for send request and save data after register.
     *
     * @param context  the context
     * @param login    the login
     * @param password the password
     * @param captcha  the captcha
     * @param userType the user type
     * @return the boolean
     */
    public static boolean tryRegister(Context context, String login, String password, String captcha, String userType){
        try {
            APIRegistrationResponse reg = ActivityStart.APIClient.register(login,password,password,userType,invite_code,readStringConfig(context,"captcha_id"),captcha);
            if (reg.getError()!=null) {
                log("have errors : "+ reg.getError());
                writeStringConfig(context, "register_last_error", reg.getError());
            } else {
                writeStringConfig(context,"token",reg.getApiSession().getToken());
                writeStringConfig(context,"curuser",login);
                return true;
            }
        }catch (Exception e){
            e.printStackTrace();
        }
        return false;
    }
}
