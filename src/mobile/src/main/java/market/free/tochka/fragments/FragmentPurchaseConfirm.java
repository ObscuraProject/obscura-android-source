package market.free.tochka.fragments;

import android.app.Fragment;
import android.content.Context;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import market.free.tochka.activity.ActivityPurchase;
import market.free.tochka.helpers.ImageClassCur;
import market.free.tochka.R;
import market.free.tochka.stores.ItemImageSyncStore;
import market.free.tochka.stores.UserAvatarSyncStore;

import static market.free.tochka.tools.FileSystem.readIntConfig;
import static market.free.tochka.tools.FileSystem.readStringConfig;
import static market.free.tochka.tools.Images.addRoundedCorners;
import static market.free.tochka.tools.Theming.applyTheme;

public class FragmentPurchaseConfirm extends Fragment {
    View view;
    Context cnt;

    Button bStep3;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_purchase_confirm, container, false);
        cnt = container.getContext();

        applyTheme(null ,view,cnt);

        ((ActivityPurchase)getActivity()).setCurentStep(3);

        bStep3 = view.findViewById(R.id.dealButtonGoToStep3);
        bStep3.setOnClickListener(view -> {
            clickThirdStepButton();
            applyTheme(null ,view,cnt);
        });

        String title = ((ActivityPurchase)getActivity()).getItemName();
        String desc = ((ActivityPurchase) getActivity()).getDesc();
        String wallet_type = ((ActivityPurchase) getActivity()).getWalletType();
        String address = ((ActivityPurchase) getActivity()).getAddress();
        String userName = ((ActivityPurchase) getActivity()).getUserName();

        TextView itemShopText = view.findViewById(R.id.itemShopText);
        itemShopText.setText(title);

        TextView itemShopDescription = view.findViewById(R.id.itemShopDescription);
        itemShopDescription.setText(desc);

        TextView tvFinalTypePayment = view.findViewById(R.id.tvFinalTypePayment);
        tvFinalTypePayment.setText(wallet_type);

        TextView tvDeliveryAddress = view.findViewById(R.id.tvDeliveryAddress);
        tvDeliveryAddress.setText(address);

        Integer price = Integer.parseInt(((ActivityPurchase) getActivity()).getCurPay());
        TextView tvOrderFinalCost = view.findViewById(R.id.tvOrderFinalCost);
        tvOrderFinalCost.setText(getString(R.string.purchase_final_price,price));

        Integer price_only = readIntConfig(cnt,"cur_payment_price");
        TextView itemShopPrice = view.findViewById(R.id.itemShopPrice);
        itemShopPrice.setText(price_only + "$");

        TextView itemShopName = view.findViewById(R.id.itemShopName);
        itemShopName.setText("@"+ userName);

        ImageView imgShopItem = view.findViewById(R.id.imgShopItem);
        ImageClassCur ivd = new ImageClassCur();
        ivd.curImgView = imgShopItem;
        ivd.curName = ((ActivityPurchase)getActivity()).getItemId();
        new RequestImageItemAsync().execute(ivd);

        ImageView imageAvatar = view.findViewById(R.id.imgShopAvatar);

        imageAvatar.setImageBitmap(UserAvatarSyncStore.getInstance().getImageUserAvatar(userName));

        TextView rateShop = view.findViewById(R.id.itemShopRate);
        String s = readStringConfig(cnt,"cur_payment_rate_shop");
        rateShop.setText(s+"");//"1000+"

        RatingBar ratebar = view.findViewById(R.id.ratingBar);
        s = readStringConfig(cnt,"cur_payment_rate_item");
        Float f= Float.parseFloat(s);
        ratebar.setRating(f);

        TextView tvDeliveryType = view.findViewById(R.id.tvDeliveryType);
        s = readStringConfig(cnt,"cur_payment_shiptype");
        tvDeliveryType.setText(s);

        return view;
    }

    private void clickThirdStepButton(){
        bStep3.setEnabled(false);
        ((ActivityPurchase)getActivity()).makeDeal();
    }

    /**
     * Request image item from server async.
     */
    private class RequestImageItemAsync extends AsyncTask<ImageClassCur, Void, ImageClassCur> {

        @Override
        protected ImageClassCur doInBackground(ImageClassCur... params) {
            String path = "/item-image/"+params[0].curName+"?size=300x300";
            params[0].curBitmap = ItemImageSyncStore.getInstance().getImageItem(path);
            return params[0];
        }

        @Override
        protected void onPostExecute(final ImageClassCur result) {
            if(result.curBitmap!=null) {
                result.curImgView.setImageBitmap(addRoundedCorners(result.curBitmap, 5));
            }else{
                //this.execute(result);
            }
        }

        @Override
        protected void onPreExecute() {}

        @Override
        protected void onProgressUpdate(Void... values) {}
    }
}
