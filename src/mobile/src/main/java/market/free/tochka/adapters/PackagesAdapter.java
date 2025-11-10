package market.free.tochka.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import market.free.tochka.activity.ActivityItemPackages;
import market.free.tochka.models.ItemPackage;
import market.free.tochka.R;

import static market.free.tochka.tools.Theming.isNightModeEnabled;
import static market.free.tochka.tools.UIHelper.findViews;

/**
 * Packages adapter.
 */
public class PackagesAdapter extends RecyclerView.Adapter<PackagesAdapter.MyViewHolder>  {

    private final List<ItemPackage> packages;
    Context cnt;

    /**
     * The type My view holder.
     */
    public static class MyViewHolder extends RecyclerView.ViewHolder {

        RelativeLayout shopItemBackground;
        TextView txtType;
        TextView txtFrom;
        TextView txtTo;
        TextView txtPrice;

        /**
         * Instantiates a new My view holder.
         *
         * @param itemView the item view
         */
        public MyViewHolder(View itemView) {
            super(itemView);

            shopItemBackground = itemView.findViewById(R.id.packagesItemBackground);

            txtType = itemView.findViewById(R.id.packageName);
            txtFrom = itemView.findViewById(R.id.packageShippingFrom);
            txtTo = itemView.findViewById(R.id.packageShippingTo);
            txtPrice = itemView.findViewById(R.id.packagePrice);
        }
    }

    /**
     * Instantiates a new Packages adapter.
     *
     * @param cnt      the cnt
     * @param packages the packages
     */
    public PackagesAdapter(Context cnt,List<ItemPackage> packages) {
        this.packages = packages;
        this.cnt = cnt;
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent,
                                                          int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.list_packages, parent, false);

        view.setOnClickListener(ActivityItemPackages.myOnClickListener);
        findViews(view, cnt);

        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(final MyViewHolder holder, final int listPosition) {

        RelativeLayout shopItemBackground = holder.shopItemBackground;

        TextView txtType = holder.txtType;
        TextView txtFrom = holder.txtFrom;
        TextView txtTo = holder.txtTo;
        TextView txtPrice = holder.txtPrice;

        ItemPackage pkg = packages.get(listPosition);

        if(isNightModeEnabled(cnt)) {
            try {
                int pL = shopItemBackground.getPaddingLeft();
                int pT = shopItemBackground.getPaddingTop();
                int pR = shopItemBackground.getPaddingRight();
                int pB = shopItemBackground.getPaddingBottom();
                shopItemBackground.setBackgroundColor(cnt.getResources().getColor(R.color.night_grey));
                shopItemBackground.setPadding(pL, pT, pR, pB);
            } catch (Exception ignored) {

            }
        }
        txtType.setText(pkg.getPackage_name());

        txtFrom.setText(pkg.getCountry_shipping_from());

        txtTo.setText(pkg.getCountry_shipping_to());

        txtPrice.setText(pkg.getPrice_usd() + " USD");
    }

    @Override
    public int getItemCount() {
        return packages.size();
    }

}