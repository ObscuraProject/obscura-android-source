package market.free.tochka.adapters;

import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.StrictMode;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.databinding.BindingAdapter;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import market.free.tochka.activity.ActivityPayment;
import market.free.tochka.databinding.ListPaymentsBinding;
import market.free.tochka.helpers.ImageClassCur;
import market.free.tochka.models.Transaction;
import market.free.tochka.R;
import market.free.tochka.tools.CryptoCurrencyNameRegistry;
import market.free.tochka.tools.Theming;
import market.free.tochka.stores.ItemImageSyncStore;
import market.free.tochka.stores.UserAvatarSyncStore;

import static market.free.tochka.tools.Debug.log;
import static market.free.tochka.tools.FileSystem.writeStringConfig;
import static market.free.tochka.tools.Theming.applyTheme;
import static market.free.tochka.tools.Images.addRoundedCorners;

/**
 * Payments adapter.
 */
public class PaymentsAdapter extends RecyclerView.Adapter<PaymentsAdapter.MyViewHolder>  {

    private final List<Transaction> payments;
    Context cnt;

    /**
     * The type My view holder.
     */
    public static class MyViewHolder extends RecyclerView.ViewHolder {
        ListPaymentsBinding binding;

        public MyViewHolder(ListPaymentsBinding itemBinding) {
            super(itemBinding.getRoot());
            this.binding = itemBinding;
        }
    }

    /**
     * Instantiates a new Payments adapter.
     *
     * @param cnt      the cnt
     * @param payments the payments
     */
    public PaymentsAdapter(Context cnt,List<Transaction> payments) {
        this.payments = payments;
        this.cnt = cnt;
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent,
                                                        int viewType) {
        ListPaymentsBinding binding =
                DataBindingUtil.inflate(LayoutInflater.from(parent.getContext()), R.layout.list_payments, parent, false);

        applyTheme(null, binding.getRoot(), cnt);

        return new MyViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(final MyViewHolder holder, final int listPosition) {
        Transaction payment = payments.get(listPosition);
        holder.binding.setItem(payment);

        RelativeLayout shopItemBackground = holder.binding.paymentsBackground;

        TextView txtType = holder.binding.paymentsType;
        TextView txtStatus = holder.binding.paymentsStatus;

        try {
            if (Theming.isNightModeEnabled(cnt)) {
                int pL = shopItemBackground.getPaddingLeft();
                int pT = shopItemBackground.getPaddingTop();
                int pR = shopItemBackground.getPaddingRight();
                int pB = shopItemBackground.getPaddingBottom();
                shopItemBackground.setBackgroundResource(R.drawable.layout_bg_start_login_reg_night);
                shopItemBackground.setPadding(pL, pT, pR, pB);
            }
        }catch (Exception ignored){

        }
        shopItemBackground.setOnClickListener((v)->{
            Intent intentApp = new Intent(cnt, ActivityPayment.class);
            intentApp.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            writeStringConfig(cnt,"cur_txid",payment.getUuid());
            writeStringConfig(cnt,"cur_shopname",payment.getStoreName());
            cnt.startActivity(intentApp);
        });

        txtType.setText(CryptoCurrencyNameRegistry.getShortCoinName(payment.getType(),false,true));

        String status = payment.getCurrentStatus();
        switch (status){
            case "PENDING":
                txtStatus.setTextColor(cnt.getResources().getColor(R.color.gold));
                break;
            case "FAILED":
                txtStatus.setTextColor(cnt.getResources().getColor(R.color.blackRed1));
                break;
            case "COMPLETED":
                txtStatus.setTextColor(cnt.getResources().getColor(R.color.basicGreenColor));
                break;
        }
        txtStatus.setText(status);
    }

    @Override
    public int getItemCount() {
        return payments.size();
    }

    /**
     * Request image item from server async.
     */
    private static class RequestImageItemAsync extends AsyncTask<ImageClassCur, Void, ImageClassCur> {

        @Override
        protected ImageClassCur doInBackground(ImageClassCur... params) {
            String path = params[0].curName;
            log(path);
            params[0].curBitmap = ItemImageSyncStore.getInstance().getImageItem(path);
            return params[0];
        }

        @Override
        protected void onPostExecute(final ImageClassCur result) {
            if(result.curBitmap!=null) {
                result.curImgView.setImageBitmap(addRoundedCorners(result.curBitmap, 5));
            }
        }

        @Override
        protected void onPreExecute() {}

        @Override
        protected void onProgressUpdate(Void... values) {}
    }

    /**
     * Request avatar from server async.
     */
    private static class RequestAvatarAsync extends AsyncTask<ImageClassCur, Void, ImageClassCur> {

        @Override
        protected ImageClassCur doInBackground(ImageClassCur... params) {
            String user = params[0].curName;
            params[0].curBitmap = UserAvatarSyncStore.getInstance().getImageUserAvatar(user);
            return params[0];
        }

        @Override
        protected void onPostExecute(final ImageClassCur result) {
            result.curImgView.setImageBitmap(result.curBitmap);
        }

        @Override
        protected void onPreExecute() {}

        @Override
        protected void onProgressUpdate(Void... values) {}
    }

    @BindingAdapter("bind:imageItemUrl")
    public static void loadItemImage(ImageView imageView, String path) {
        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
        StrictMode.setThreadPolicy(policy);

        ImageClassCur ivd = new ImageClassCur();
        ivd.curImgView = imageView;
        ivd.curName = path;
        new RequestImageItemAsync().execute(ivd);
    }

    @BindingAdapter("bind:imageAvatarUrl")
    public static void loadAvatarImage(ImageView imageView, String path) {
        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
        StrictMode.setThreadPolicy(policy);

        ImageClassCur avd = new ImageClassCur();
        avd.curImgView = imageView;
        avd.curName = path;
        new RequestAvatarAsync().execute(avd);
    }

//    private void listShortClick(Integer position){
//        Intent intentApp = new Intent(getApplicationContext(), ActivityPayment.class);
//        writeStringConfig(getApplicationContext(),"cur_txid",pitems.get(+position).getUuid());
//        writeStringConfig(getApplicationContext(),"cur_shopname",pitems.get(+position).getStoreName());
//        startActivity(intentApp);
//        finish();
//    }
//
//    private boolean listLongClick(int index){
//        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
//        ClipData clip = ClipData.newPlainText("txid", pitems.get(+index).getUuid());
//        clipboard.setPrimaryClip(clip);
//        Toast.makeText(getApplicationContext(),"TX : " +pitems.get(+index).getUuid() + " copied to clipboard", Toast.LENGTH_LONG).show();
//        return true;
//    }
}
