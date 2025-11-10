package market.free.tochka.fragments;

import android.app.Fragment;
import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;

import market.free.tochka.activity.ActivityAuth;
import market.free.tochka.activity.ActivitySearchForm;
import market.free.tochka.activity.ActivityStart;
import market.free.tochka.models.APIAuthenticationResponse;
import market.free.tochka.R;

import static market.free.tochka.tools.Debug.log;
import static market.free.tochka.tools.FileSystem.readStringConfig;
import static market.free.tochka.tools.FileSystem.writeStringConfig;
import static market.free.tochka.tools.UserPersistentStorage.updateUserInfoAfterAuth;

/**
 * Fragment auth login 2 fa.
 */
public class FragmentAuthLogin2FA extends Fragment {
    View view;
    Context cnt;
    EditText fa2;
    Button clickButton;
    String key;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_auth_login_2fa, container, false);
        cnt = container.getContext();

        fa2 = view.findViewById(R.id.editText2facode);

        clickButton = view.findViewById(R.id.buttonCheck2fa);
        clickButton.setOnClickListener((View v) -> {
            key = fa2.getText().toString();
            new Send2FACodeAsync().execute();
        });

        return view;
    }

    /**
     * Send 2fa code to server and update data async.
     */
    private class Send2FACodeAsync extends AsyncTask<Void, Void, Boolean> {

        @Override
        protected Boolean doInBackground(Void... params) {
            try {
                if(auth2fa(cnt,key)) {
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
        protected void onPostExecute(Boolean result) {
            Intent intentApp;
            if(result){
                intentApp = new Intent(cnt, ActivitySearchForm.class);
                intentApp.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intentApp);
            }else{
                intentApp = new Intent(cnt, ActivityAuth.class);
                intentApp.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intentApp);
            }
        }

        @Override
        protected void onPreExecute() {}

        @Override
        protected void onProgressUpdate(Void... values) {}
    }

    /**
     * Function for auth user with 2fa.
     *
     * @param context the context
     * @param key     the key
     * @return the boolean
     */
    public static boolean auth2fa(Context context,String key){

        try {
            APIAuthenticationResponse response = ActivityStart.APIClient.login2FA(readStringConfig(context,"username"),readStringConfig(context,"passphrase"),key);
            writeStringConfig(context,"username","");
            writeStringConfig(context,"passphrase","");
            if (response.getError().length()>0) {
                log("have errors");
                writeStringConfig(context,"token","");
                writeStringConfig(context,"curuser","");
                return false;
            } else {
                return true;
            }
        }catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}
