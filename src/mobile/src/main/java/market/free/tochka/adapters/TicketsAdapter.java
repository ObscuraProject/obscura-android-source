package market.free.tochka.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import market.free.tochka.activity.ActivityTicketsList;
import market.free.tochka.models.Tickets;
import market.free.tochka.R;

import static market.free.tochka.tools.Theming.isNightModeEnabled;
import static market.free.tochka.tools.UIHelper.findViews;

/**
 * Tickets adapter.
 */
public class TicketsAdapter extends RecyclerView.Adapter<TicketsAdapter.MyViewHolder>  {

    private final List<Tickets> tickets;
    Context cnt;

    /**
     * The type My view holder.
     */
    public static class MyViewHolder extends RecyclerView.ViewHolder {

        LinearLayout shopItemBackground;
        TextView ticketTitle;
        TextView ticketStatus;
        TextView ticketTimeUpdate;
        ImageView ticketIconStatus;

        /**
         * Instantiates a new My view holder.
         *
         * @param itemView the item view
         */
        public MyViewHolder(View itemView) {
            super(itemView);

            shopItemBackground = itemView.findViewById(R.id.ticketItemBackground);

            ticketTitle = itemView.findViewById(R.id.ticketTitle);
            ticketStatus = itemView.findViewById(R.id.ticketStatus);
            ticketTimeUpdate = itemView.findViewById(R.id.ticketTimeUpdate);
            ticketIconStatus = itemView.findViewById(R.id.ticketIconStatus);
        }
    }

    /**
     * Instantiates a new Tickets adapter.
     *
     * @param cnt     the cnt
     * @param tickets the tickets
     */
    public TicketsAdapter(Context cnt,List<Tickets> tickets) {
        this.tickets = tickets;
        this.cnt = cnt;
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent,
                                           int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.list_tickets_item, parent, false);

        view.setOnClickListener(ActivityTicketsList.myOnClickListener);
        findViews(view, cnt);

        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(final MyViewHolder holder, final int listPosition) {

        LinearLayout shopItemBackground = holder.shopItemBackground;

        TextView ticketTitle = holder.ticketTitle;
        TextView ticketStatus = holder.ticketStatus;
        TextView ticketTimeUpdate = holder.ticketTimeUpdate;
        ImageView ticketIconStatus = holder.ticketIconStatus;

        Tickets ticket = tickets.get(listPosition);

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

        ticketTitle.setText(ticket.getTitle());

        ticketStatus.setText(ticket.getCurrentStatus());

        ticketTimeUpdate.setText("("+ticket.getUpdatedAtStr()+")");

        switch (ticket.getCurrentStatus()){
            case "CLOSED":
                ticketIconStatus.setBackground(cnt.getDrawable(R.drawable.ic_check_circle_black_24dp));
                ticketStatus.setTextColor(cnt.getColor(R.color.basicGreenColor));
                break;
            case "OPENED":
                ticketIconStatus.setBackground(cnt.getDrawable(R.drawable.ic_help_outline_black_24dp));
                ticketStatus.setTextColor(cnt.getColor(R.color.black));
                break;
            case "NEW":
                ticketIconStatus.setBackground(cnt.getDrawable(R.drawable.ic_help_outline_black_24dp));
                ticketStatus.setTextColor(cnt.getColor(R.color.black));
                break;
            default:

                break;
        }
    }

    @Override
    public int getItemCount() {
        return tickets.size();
    }

}
