package market.free.tochka.fragments;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.annotation.TargetApi;
import android.app.Fragment;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Toast;

import com.google.android.material.snackbar.Snackbar;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

import market.free.tochka.activity.ActivitySearchForm;
import market.free.tochka.activity.ActivityStart;
import market.free.tochka.config.ConfigKeys;
import market.free.tochka.helpers.BitmapCaptcha;
import market.free.tochka.models.APIAuthenticationResponse;
import market.free.tochka.R;

import static android.content.Context.INPUT_METHOD_SERVICE;
import static market.free.tochka.tools.Debug.log;
import static market.free.tochka.tools.FileSystem.readStringConfig;
import static market.free.tochka.tools.FileSystem.writeStringConfig;
import static market.free.tochka.tools.Images.addRoundedCorners;
import static market.free.tochka.tools.UserPersistentStorage.updateUserInfoAfterAuth;

/**
 * Fragment auth login form.
 */
public class FragmentAuthLoginForm extends Fragment {
    View view;
    Context cnt;

    private EditText mLoginView,mPasswordView,mCaptchaView;
    private RelativeLayout mProgressView;
    private LinearLayout loginFormStart;
    private ImageView imgCapthca;

    private Bitmap img;

    String email,password, captcha;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_auth_login_form, container, false);
        cnt = container.getContext();

        mLoginView = view.findViewById(R.id.email);

        mPasswordView = view.findViewById(R.id.password);

        mCaptchaView = view.findViewById(R.id.captcha_login);

        Button mEmailSignInButton = view.findViewById(R.id.email_sign_in_button);
        mEmailSignInButton.setOnClickListener((View view) -> attemptLogin());

        mProgressView = getActivity().findViewById(R.id.linlaHeaderProgress);
        loginFormStart = getActivity().findViewById(R.id.loginformstart);

        imgCapthca = view.findViewById(R.id.imgCapthca);
        new RequestCaptchaAsync().execute();

        ImageView startScan = view.findViewById(R.id.loginScanQRCode);
        startScan.setOnClickListener((View v) -> {
            ActivityStart.workData.setCurrentActivity("other");
            IntentIntegrator.forFragment(FragmentAuthLoginForm.this)
                    .setOrientationLocked(false)
                    .initiateScan();

        });

        return view;
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if(result != null) {
            if(result.getContents() == null) {
                Toast.makeText(getActivity(), getString(R.string.login_cancelled), Toast.LENGTH_LONG).show();
            } else {
                String token = result.getContents();
                if(token.length()>0 ){
                    writeStringConfig(cnt, ConfigKeys.token,token);
                    ActivityStart.APIClient.setToken(token);
                    new UpdateUserInfoAsync().execute();
                }else{
                    Toast.makeText(getActivity(), getString(R.string.login_error_read_data), Toast.LENGTH_LONG).show();
                }
            }
        } else {
            super.onActivityResult(requestCode, resultCode, data);
        }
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
     * Validate and send request login to server
     */
    private void attemptLogin(){
        hideSoftKeyboard();
        showProgress(true);

        mLoginView.setError(null);
        mPasswordView.setError(null);

        email = mLoginView.getText().toString();
        password = mPasswordView.getText().toString();
        captcha = mCaptchaView.getText().toString();

        boolean cancel = false;
        View focusView = null;

        if (!TextUtils.isEmpty(password) && !isPasswordValid(password)) {
            mPasswordView.setError(getString(R.string.error_invalid_password));
            focusView = mPasswordView;
            cancel = true;
        }

        if (TextUtils.isEmpty(email)) {
            mLoginView.setError(getString(R.string.error_field_required));
            focusView = mLoginView;
            cancel = true;
        }

        if(TextUtils.isEmpty(captcha)){
            mCaptchaView.setError(getString(R.string.login_enter_captcha));
            focusView = mCaptchaView;
            cancel = true;
        }

        if (cancel) {
            focusView.requestFocus();
            showProgress(false);
        }else {
            loginFormStart.setVisibility(View.GONE);
            mProgressView.setVisibility(View.VISIBLE);
            LoginAsync runner = new LoginAsync();
            runner.execute();
        }
    }

    private boolean isPasswordValid(String password) {
        return password.length() > 4;
    }

    @TargetApi(Build.VERSION_CODES.HONEYCOMB_MR2)
    private void showProgress(final boolean show) {
        int shortAnimTime = getResources().getInteger(android.R.integer.config_shortAnimTime);

        mProgressView.setVisibility(show ? View.VISIBLE : View.GONE);
        mProgressView.animate().setDuration(shortAnimTime).alpha(
                show ? 1 : 0).setListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                mProgressView.setVisibility(show ? View.VISIBLE : View.GONE);
            }
        });
    }

    /**
     * Request captcha image from server async.
     */
    private class RequestCaptchaAsync extends AsyncTask<Void, Void, Boolean> {

        @Override
        protected Boolean doInBackground(Void... params) {
            try {
                BitmapCaptcha bitmapCaptcha = ActivityStart.APIClient.getCaptcha("login");
                writeStringConfig(cnt, "captcha_id", bitmapCaptcha.captchaId);
                img = bitmapCaptcha.captcha;
            }catch (Exception e){
                e.printStackTrace();
                return false;
            }
            return true;
        }

        @Override
        protected void onPostExecute(Boolean result) {
            if(result) {
                imgCapthca.setImageBitmap(addRoundedCorners(img,10));
            }else{
                View parentLayout = getActivity().findViewById(android.R.id.content);
                Snackbar.make(parentLayout, "Error load captcha", Snackbar.LENGTH_LONG).show();
                //new RequestCaptchaAsync().execute();
            }
        }

        @Override
        protected void onPreExecute() {}

        @Override
        protected void onProgressUpdate(Void... values) {}
    }

    /**
     * APIMobileAppResponse user info async.
     */
    private class UpdateUserInfoAsync extends AsyncTask<Void, Void, Boolean> {

        @Override
        protected Boolean doInBackground(Void... params) {
            return updateUserInfoAfterAuth(cnt);
        }

        @Override
        protected void onPostExecute(Boolean result) {
            if(result){
                Intent intentApp = new Intent(cnt, ActivityStart.class);
                intentApp.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intentApp);
                getActivity().finish();
            }else{
                Toast.makeText(getActivity(),getString(R.string.login_auth_error),Toast.LENGTH_LONG).show();
            }
        }

        @Override
        protected void onPreExecute() {}

        @Override
        protected void onProgressUpdate(Void... values) {}
    }

    /**
     * Request login to server async
     */
    private class LoginAsync extends AsyncTask<Void, Void, Integer> {

        @Override
        protected Integer doInBackground(Void... params) {
            Integer status = 0;
            try {
                status = tryLogin(cnt, email, password, captcha);
            }catch (Exception e){
                return 0;
            }

            if(status>0){
                if(!updateUserInfoAfterAuth(cnt)) return 0;
            }
            return status;
        }


        @Override
        protected void onPostExecute(Integer result) {
            if (result > 0) {
                Intent intentApp = null;
                if (result == 1) {
                    intentApp = new Intent(cnt, ActivitySearchForm.class);
                    intentApp.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    cnt.startActivity(intentApp);
                    getActivity().finish();
                }
                if (result == 2) {
                    Tools.loadFragmentWithParam(getTargetFragment(), new FragmentAuthLogin2FA(), R.id.authFrame, "authLoginForm", "auth2FA");
                }
            } else {
                resetAgain();
            }
        }


        @Override
        protected void onPreExecute() {

        }

    }

    private void resetAgain(){
        ActivityStart.APIClient.setToken("");
        writeStringConfig(cnt,"token", "");
        loginFormStart.setVisibility(View.VISIBLE);
        mProgressView.setVisibility(View.GONE);
        mCaptchaView.setText("");
        imgCapthca.setImageBitmap(null);

        new UpdateUserInfoAsync().execute();

        Toast.makeText(cnt,getString(R.string.login_auth_error),Toast.LENGTH_LONG).show();
        View parentLayout = getActivity().findViewById(android.R.id.content);
        Snackbar.make(parentLayout, readStringConfig(cnt,"login_last_error"), Snackbar.LENGTH_LONG).show();

        new RequestCaptchaAsync().execute();
    }

    /**
     * Function for auth user with login.
     *
     * @param context  the context
     * @param login    the login
     * @param password the password
     * @param captcha  the captcha
     * @return the integer
     */
    public static Integer tryLogin(Context context, String login,String password,String captcha) throws Exception{
        APIAuthenticationResponse APIAuthenticationResponse = ActivityStart.APIClient.login(login,password,readStringConfig(context,"captcha_id"),captcha);

        if(APIAuthenticationResponse.getError()!=null){
            writeStringConfig(context,"login_last_error", APIAuthenticationResponse.getError());
            writeStringConfig(context,"token", "");
            return 0;
        }else{
            log("no errors");
            if(APIAuthenticationResponse.getApiSession().is2FASession()){
                writeStringConfig(context,"username",login);
                writeStringConfig(context,"passphrase",password);
                writeStringConfig(context,"token", APIAuthenticationResponse.getApiSession().getToken());
                String secret_key = APIAuthenticationResponse.getSecretText();
                writeStringConfig(context,"secret_text",secret_key);

                ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText("text", secret_key);
                clipboard.setPrimaryClip(clip);
                ActivityStart.workData.setLogin(login);
                return 2;
            }else{
                writeStringConfig(context,"token", APIAuthenticationResponse.getApiSession().getToken());
                ActivityStart.workData.setLogin(login);
                return 1;
            }
        }
    }

}
