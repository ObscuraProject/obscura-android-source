package market.free.tochka.activity;

import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.RelativeLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;

import java.util.List;
import java.util.Vector;

import market.free.tochka.adapters.TicketsAdapter;
import market.free.tochka.R;
import market.free.tochka.helpers.SpacesItemDecorationVerticalOnly;
import market.free.tochka.models.Tickets;

import static market.free.tochka.tools.BottomMenuHelper.initBottomMenu;
import static market.free.tochka.tools.Debug.log;
import static market.free.tochka.tools.Theming.applyTheme;
import static market.free.tochka.tools.UIHelper.checkSecuredActivity;
import static market.free.tochka.tools.UIHelper.setupDrawer;
import static market.free.tochka.tools.UIHelper.setupNonScreenShot;


/**
 * Activity showing all tickets (support requests)
 */
public class ActivityTicketsList extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {
    public static View.OnClickListener myOnClickListener;
    static Context cnt;
    static List<Tickets> sitems;
    static RecyclerView listRecycle;
    RelativeLayout linlaHeaderProgress;
    FloatingActionButton fabCreateTicket;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        myOnClickListener = new MyOnClickListener(this);

        setupNonScreenShot(this);

        setContentView(R.layout.activity_tickets_list);

        ActivityStart.workData.setCurrentActivity(this.getClass().toString());

        cnt = getApplicationContext();

        setupDrawer(cnt, this);
        initBottomMenu(this, "");

        linlaHeaderProgress = findViewById(R.id.linlaHeaderProgress);
        linlaHeaderProgress.setVisibility(View.VISIBLE);

        listRecycle = findViewById(R.id.ticketsRecycle);
        int spacingInPixels = 15;
        listRecycle.addItemDecoration(new SpacesItemDecorationVerticalOnly(spacingInPixels));

        fabCreateTicket = findViewById(R.id.fabCreateTicket);
        fabCreateTicket.setOnClickListener(v -> startActivity(new Intent(cnt, ActivityTicketCreate.class)));

        new RequestTicketsItemsAsync().execute();

        applyTheme(this, null, cnt);
    }

    @Override
    public void onBackPressed() {
        DrawerLayout drawer = findViewById(R.id.drawer_layout);
        if (drawer.isDrawerOpen(GravityCompat.START)) {
            drawer.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onNavigationItemSelected(MenuItem item) {
        //setMenuClick(getApplicationContext(),this,item);
        return true;
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        checkSecuredActivity(this);
    }

    /**
     * Helper class for event click on list.
     */
    private static class MyOnClickListener implements View.OnClickListener {

        private final Context context;

        private MyOnClickListener(Context context) {
            this.context = context;
        }

        @Override
        public void onClick(View v) {
            int selectedItemPosition = listRecycle.getChildPosition(v);

            Tickets ticket = sitems.get(selectedItemPosition);

            Intent intentApp = new Intent(cnt, ActivityTicket.class);
            Bundle bundle = new Bundle();
            bundle.putString("uuid", ticket.getUuid());
            bundle.putString("title", ticket.getTitle());
            bundle.putString("status", ticket.getCurrentStatus());
            intentApp.putExtras(bundle);
            intentApp.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            cnt.startActivity(intentApp);
        }
    }

    /**
     * Request tickets items async task.
     */
    class RequestTicketsItemsAsync extends AsyncTask<Void, Void, Tickets[]> {

        @Override
        protected Tickets[] doInBackground(Void... voids) {
            try {
                return ActivityStart.APIClient.listTickets();
            } catch (Exception e) {
                return null;
            }
        }

        @Override
        protected void onPostExecute(Tickets[] items) {
            if (items != null) {
                sitems = new Vector<>();
                String closed_status = "CLOSED";
                for (Tickets i : items) {
                    if (!i.getCurrentStatus().equals(closed_status)) {
                        sitems.add(i);
                        log(i.getTitle());
                    }
                }
                for (Tickets i : items) {
                    if (i.getCurrentStatus().equals(closed_status)) {
                        sitems.add(i);
                        log(i.getTitle());
                    }
                }

                TicketsAdapter newAdapter = new TicketsAdapter(cnt, sitems);
                linlaHeaderProgress.setVisibility(View.GONE);

                LinearLayoutManager layoutManager = new LinearLayoutManager(cnt);
                listRecycle.setLayoutManager(layoutManager);
                listRecycle.setItemAnimator(new DefaultItemAnimator());
                listRecycle.setVisibility(View.VISIBLE);
                listRecycle.setAdapter(newAdapter);
            } else {
                linlaHeaderProgress.setVisibility(View.GONE);
                //Toast.makeText(context,"Load error",Toast.LENGTH_LONG).show();
            }
        }
    }
}
