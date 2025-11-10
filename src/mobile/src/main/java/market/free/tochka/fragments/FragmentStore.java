package market.free.tochka.fragments;

import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Collections;
import java.util.List;
import java.util.Vector;

import market.free.tochka.activity.ActivityPMView;
import market.free.tochka.activity.ActivityStore;
import market.free.tochka.adapters.ItemsShopAdapter;
import market.free.tochka.adapters.RatesAdapter;
import market.free.tochka.helpers.ImageClassCur;
import market.free.tochka.helpers.SpacesItemDecoration;
import market.free.tochka.models.Item;
import market.free.tochka.models.RatingReview;
import market.free.tochka.R;
import market.free.tochka.stores.StoreDetailsStore;
import market.free.tochka.stores.UserAvatarSyncStore;

import static market.free.tochka.tools.Theming.applyTheme;
import static market.free.tochka.tools.UIHelper.findViews;

/**
 * Fragment store.
 */
public class FragmentStore extends Fragment {
    public static final String ARG_PAGE = "ARG_PAGE";
    private int mPage;
    private Context cnt;

    /**
     * New instance fragment store.
     *
     * @param page the page
     * @return the fragment store
     */
    public static FragmentStore newInstance(int page) {
        Bundle args = new Bundle();
        args.putInt(ARG_PAGE, page);
        FragmentStore fragment = new FragmentStore();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mPage = getArguments().getInt(ARG_PAGE);
        }
        cnt = this.getActivity().getApplicationContext();
    }

    private View createPage1(@NonNull LayoutInflater inflater, final ViewGroup container){
        final View view = inflater.inflate(R.layout.tab_store_items, container, false);

        applyTheme(null, view, container.getContext());

        String storeName = ((ActivityStore)getActivity()).store;

        List<Item> sitems = new Vector<>();
        try {
            Collections.addAll(sitems, StoreDetailsStore.getInstance().getItems(storeName).getItems());
        }catch (Exception e){
            e.printStackTrace();
        }

        RecyclerView listRecycle = view.findViewById(R.id.itemsStoreRecycle);
        int spacingInPixels = 15;
        listRecycle.addItemDecoration(new SpacesItemDecoration(spacingInPixels));
        ItemsShopAdapter adapter = new ItemsShopAdapter((AppCompatActivity)getActivity(), cnt,sitems);
        RecyclerView.LayoutManager mLayoutManager = new GridLayoutManager(getContext(), 2);
        listRecycle.setLayoutManager(mLayoutManager);
        listRecycle.setItemAnimator(new DefaultItemAnimator());
        listRecycle.setAdapter(adapter);

        return view;
    }

    private View createPage2(@NonNull LayoutInflater inflater,final ViewGroup container){
        final View view = inflater.inflate(R.layout.tab_store_reviews, container, false);
        applyTheme(null, view, container.getContext());

        String storeName = ((ActivityStore)getActivity()).store;

        if (StoreDetailsStore.getInstance().getItems(storeName).getStore().getRating_reviews()!=null) {
            RatingReview[] ritems = StoreDetailsStore.getInstance().getItems(storeName).getStore().getRating_reviews();

            List<RatingReview> fritems = new Vector<>();
            int j = 0;
            for (RatingReview i : ritems) {
                fritems.add(i);
                j++;
            }

            if (j > 0){
                RecyclerView listRecycle = view.findViewById(R.id.storeRateRecycle);
                int spacingInPixels = 15;
                listRecycle.addItemDecoration(new SpacesItemDecoration(spacingInPixels));
                RatesAdapter adapter = new RatesAdapter(cnt,fritems);
                RecyclerView.LayoutManager mLayoutManager = new LinearLayoutManager(getContext());
                listRecycle.setLayoutManager(mLayoutManager);
                listRecycle.setItemAnimator(new DefaultItemAnimator());
                listRecycle.setAdapter(adapter);
            }

        } else {

        }

        return view;
    }

    private View createPage3(@NonNull LayoutInflater inflater,final ViewGroup container){
        final View view = inflater.inflate(R.layout.tab_store_about, container, false);

        String storeNameText = ((ActivityStore)getActivity()).store;

        findViews(view, getContext());
        TextView descr = view.findViewById(R.id.storeDescription);
        descr.setText(StoreDetailsStore.getInstance().getItems(storeNameText).getStore().getLong_description());

        Button vendorSendPM = view.findViewById(R.id.vendorSendPM);
        vendorSendPM.setOnClickListener(v -> {
            Intent intentApp = new Intent(cnt, ActivityPMView.class);
            Bundle bundle = new Bundle();
            bundle.putString("login",storeNameText) ;
            intentApp.putExtras(bundle);
            startActivity(intentApp);
        });

        TextView itemShopRate = view.findViewById(R.id.itemShopRate);
        itemShopRate.setText(StoreDetailsStore.getInstance().getItems(storeNameText).getStore().getStoreRateString());

        TextView storeName = view.findViewById(R.id.itemShopName);
        storeName.setText("@"+storeNameText);

        ImageView imageAvatar = view.findViewById(R.id.imgShopAvatar);
        ImageClassCur avd = new ImageClassCur();
        avd.curImgView = imageAvatar;
        avd.curName = storeNameText;
        new RequestAvatarAsync().execute(avd);

        RatingBar ratingBar = view.findViewById(R.id.ratingBar);
        ratingBar.setRating(Float.parseFloat(StoreDetailsStore.getInstance().getItems(storeNameText).getStore().getStoreRateString().replace(",",".")));

        return view;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, final ViewGroup container,
                             Bundle savedInstanceState) {

        switch (mPage){
            case 1:
                return createPage1(inflater,container);
            case 2:
                return createPage2(inflater,container);
            case 3:
                return createPage3(inflater,container);
        }

        return null;
    }

    /**
     * Request avatar from server async.
     */
    private class RequestAvatarAsync extends AsyncTask<ImageClassCur, Void, ImageClassCur> {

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

    }
}
