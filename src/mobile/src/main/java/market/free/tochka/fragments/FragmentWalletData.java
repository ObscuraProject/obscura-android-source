package market.free.tochka.fragments;

import android.app.Fragment;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

import market.free.tochka.activity.ActivityStart;
import market.free.tochka.activity.ActivityWallet;
import market.free.tochka.helpers.BitmapCaptcha;
import market.free.tochka.R;

import static market.free.tochka.tools.Debug.log;
import static market.free.tochka.tools.FileSystem.readStringConfig;
import static market.free.tochka.tools.Theming.applyTheme;
import static market.free.tochka.tools.UIHelper.addKeyboardListener;
import static market.free.tochka.tools.UIHelper.findViews;
import static market.free.tochka.tools.UIHelper.displayCryptoAddressQRCode;

/**
 * Fragment wallet data.
 */
public class FragmentWalletData extends Fragment {

    String wallet_name, wallet_short, wallet_amount, wallet_address;
    View view;
    Context cnt;
    Bitmap img;
    ImageView imfCaptcha;
    TextView paymentAmount, paymentAddress, walletWithdrawLabel;
    Button walletSend, btnSetMax;
    LinearLayout walletDataCopy;

    /**
     * New instance fragment wallet data.
     *
     * @param wallet_name  the wallet name
     * @param wallet_short the wallet short
     * @return the fragment wallet data
     */
    public static FragmentWalletData newInstance(String wallet_name, String wallet_short){
        FragmentWalletData fragment = new FragmentWalletData();

        Bundle bundle = new Bundle();
        bundle.putString("wallet_name", wallet_name);
        bundle.putString("wallet_short", wallet_short);

        fragment.setArguments(bundle);

        return fragment;
    }

    private void readBundle(Bundle bundle) {
        if (bundle != null) {
            wallet_name = bundle.getString("wallet_name");
            wallet_short = bundle.getString("wallet_short");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_wallet_data, container, false);
        cnt = container.getContext();

        readBundle(getArguments());

        getActivity().setTitle(getString(R.string.wallet_title) + " " + wallet_name);

        applyTheme(null, view, container.getContext());
        findViews(view,container.getContext());

        addKeyboardListener((AppCompatActivity) getActivity(),R.id.ScrlView);

        imfCaptcha = view.findViewById(R.id.imgCapthca);
        paymentAmount = view.findViewById(R.id.paymentAmount);
        paymentAddress = view.findViewById(R.id.paymentAddress);
        walletWithdrawLabel = view.findViewById(R.id.walletWithdrawLaberl);
        walletSend = view.findViewById(R.id.walletSend);
        btnSetMax = view.findViewById(R.id.amountButtonMax);
        walletDataCopy = view.findViewById(R.id.walletDataCopy);

        wallet_amount = readStringConfig(cnt,wallet_short +"_balance");
        wallet_address = readStringConfig(cnt,wallet_short+ "_wallet");

        displayCryptoAddressQRCode(view,wallet_address,(getActivity().findViewById(R.id.linlaHeaderProgress)).getWidth(),R.id.walletQrCode);

        paymentAmount.setText(wallet_amount);
        paymentAddress.setText(wallet_address);
        walletWithdrawLabel.setText("Withdraw "+wallet_short);

        walletDataCopy.setOnClickListener((View v) ->copyWalletToClipboard());
        paymentAddress.setOnClickListener((View v) -> copyWalletToClipboard());

        walletSend.setOnClickListener((View v) -> walletSendButton());

        btnSetMax.setOnClickListener((View v) -> ((TextView)view.findViewById(R.id.walletAmount)).setText(wallet_amount));

        ImageView startScan = view.findViewById(R.id.walletStartScanCamera);
        startScan.setOnClickListener((View v) -> {
            ActivityStart.workData.setCurrentActivity("other");
            IntentIntegrator.forFragment(FragmentWalletData.this)
                    .setOrientationLocked(false)
                    .initiateScan();

        });

        new RequestCaptchaAsync().execute();

        return view;
    }

    private void copyWalletToClipboard(){
        String wallet = paymentAddress.getText().toString();
        ClipboardManager clipboard = (ClipboardManager) cnt.getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("wallet", wallet);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(cnt,getString(R.string.wallet_toast_message_copied_wallet,wallet), Toast.LENGTH_LONG).show();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if(result != null) {
            if(result.getContents() == null) {
                Toast.makeText(cnt, "Cancelled", Toast.LENGTH_LONG).show();
            } else {
                String url = result.getContents();
                log(url);
                String address = "", label = "", amount = "";
                url = url.replace("?","&").replace(wallet_name + ":", "http://localhost/?address=");
                log(url);
                address = Uri.parse(url).getQueryParameter("address");
                amount = Uri.parse(url).getQueryParameter("amount");

                ((TextView)view.findViewById(R.id.walletAmount)).setText(amount);
                ((TextView)view.findViewById(R.id.walletAddress)).setText(address);
            }
        } else {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }

    /**
     * Request captcha from server async.
     */
    private class RequestCaptchaAsync extends AsyncTask<Void, Void, Bitmap> {

        @Override
        protected Bitmap doInBackground(Void... params) {
            try {
                String captchaId = readStringConfig(cnt, "w_captcha");
                BitmapCaptcha bitmapCaptcha = ActivityStart.APIClient.getCaptcha(captchaId);
                img = bitmapCaptcha.captcha;
                return img;
            }catch (Exception e){
                e.printStackTrace();
            }
            return null;
        }

        @Override
        protected void onPostExecute(Bitmap result) {
            imfCaptcha.setImageBitmap(result);
        }

        @Override
        protected void onPreExecute() {}

        @Override
        protected void onProgressUpdate(Void... values) {}
    }

    private void walletSendButton(){
        String capthca_id = readStringConfig(cnt,"w_captcha");
        String capthca = ((TextView)view.findViewById(R.id.walletCapthca)).getText().toString();
        String amount = ((TextView)view.findViewById(R.id.walletAmount)).getText().toString();
        String wallet = ((TextView)view.findViewById(R.id.walletAddress)).getText().toString();
        boolean checkBalance = false;

        if(amount.length()==0){
            Toast.makeText(cnt,"Not correct amount",Toast.LENGTH_LONG).show();
            return;
        }

        if(Float.parseFloat(amount)>=Float.parseFloat(wallet_amount) && Float.parseFloat(wallet_amount)>0)checkBalance=true;
        if(checkBalance){
            Toast.makeText(cnt,"Not correct balance",Toast.LENGTH_LONG).show();
            return;
        }else{
            if(Float.parseFloat(amount)==0){
                Toast.makeText(cnt,"Not correct balance",Toast.LENGTH_LONG).show();
                return;
            }
        }
        if(wallet.length()>0 && amount.length()>0 && capthca.length()>0) {
            try {
                if(ActivityStart.APIClient.sendCoins(wallet_name, capthca_id, capthca, amount, wallet)){
                    Intent intentApp = new Intent(cnt, ActivityWallet.class);
                    startActivity(intentApp);
                }
            }catch (Exception e){
                e.printStackTrace();
                Toast.makeText(cnt,"Error send request",Toast.LENGTH_LONG).show();
            }
        }else{
            Toast.makeText(cnt,"Please get valid data",Toast.LENGTH_LONG).show();
        }
    }
}
