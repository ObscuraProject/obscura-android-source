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

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.stfalcon.chatkit.dialogs.DialogsList;
import com.stfalcon.chatkit.dialogs.DialogsListAdapter;

import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import market.free.tochka.R;
import market.free.tochka.viewmodels.ChatMessage;
import market.free.tochka.viewmodels.ChatUser;
import market.free.tochka.viewmodels.MessagesThreadSummary;
import market.free.tochka.helpers.ImageClassCur;
import market.free.tochka.models.MessagesThread;
import market.free.tochka.stores.UserAvatarSyncStore;

import static market.free.tochka.tools.BottomMenuHelper.initBottomMenu;
import static market.free.tochka.tools.Debug.log;
import static market.free.tochka.tools.Strings.stringToDate;
import static market.free.tochka.tools.Theming.applyTheme;
import static market.free.tochka.tools.UIHelper.checkSecuredActivity;
import static market.free.tochka.tools.UIHelper.setupDrawer;
import static market.free.tochka.tools.UIHelper.setupNonScreenShot;

/**
 * Activity showing private message list
 */
public class ActivityPMList extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    Context cnt;
    RelativeLayout linlaHeaderProgress;
    DialogsList listView;
    FloatingActionButton fabCreateTicket;
    List<MessagesThread> sitems;
    ArrayList<MessagesThreadSummary> chats = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setupNonScreenShot(this);

        setContentView(R.layout.activity_pmlist);

        ActivityStart.workData.setCurrentActivity(this.getClass().toString());

        cnt = getApplicationContext();

        setupDrawer(cnt, this);
        initBottomMenu(this, "");

        fabCreateTicket = findViewById(R.id.fabNewPMMessage);
        listView = findViewById(R.id.dialogsList);

        linlaHeaderProgress = findViewById(R.id.linlaHeaderProgress);
        linlaHeaderProgress.setVisibility(View.VISIBLE);

        fabCreateTicket.setVisibility(View.GONE);
        fabCreateTicket.setOnClickListener(v -> {
            //startActivity(new Intent(context,ActivityPMView.class));
        });

        new RequestPMItemsAsyncTask().execute();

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
     * Request for private message list
     */
    class RequestPMItemsAsyncTask extends AsyncTask<Void, Void, MessagesThread[]> {

        @Override
        protected MessagesThread[] doInBackground(Void... voids) {
            try {
                return ActivityStart.APIClient.listPM();
            } catch (Exception e) {
                return null;
            }
        }

        @Override
        protected void onPostExecute(MessagesThread[] items) {
            if (items != null) {


                sitems = new Vector<>();
                for (MessagesThread i : items) {
                    if(!i.getDisplay_username().equals(ActivityStart.workData.getLogin())) {
                        sitems.add(i);
                        ArrayList<ChatUser> users = new ArrayList<>();
                        ChatUser ncu = new ChatUser("0", i.getDisplay_username(), "", false);
                        users.add(ncu);

                        ChatMessage lcm = new ChatMessage("0", ncu, "Click to read", stringToDate(i.getLast_updated()));

                        MessagesThreadSummary dlg = new MessagesThreadSummary("0", i.getDisplay_username(), i.getDisplay_username(), users, lcm, i.getNumberOfMessages());

                        chats.add(dlg);
                    }
                }

                linlaHeaderProgress.setVisibility(View.GONE);
                DialogsListAdapter dialogsListAdapter = new DialogsListAdapter<>((imageView, url, payload) -> {
                    ImageClassCur avd = new ImageClassCur();
                    avd.curImgView = imageView;
                    avd.curName = url;
                    log(url);
                    new LoadAvatarAsync().execute(avd);
                });
                dialogsListAdapter.setItems(chats);
                dialogsListAdapter.setOnDialogClickListener((DialogsListAdapter.OnDialogClickListener<MessagesThreadSummary>) dialog -> {
                    Intent intentApp = new Intent(cnt, ActivityPMView.class);
                    Bundle bundle = new Bundle();
                    bundle.putString("login", dialog.getUsers().get(0).getName());
                    intentApp.putExtras(bundle);
                    startActivity(intentApp);
                });
                listView.setAdapter(dialogsListAdapter);

                listView.setVisibility(View.VISIBLE);
            } else {
                linlaHeaderProgress.setVisibility(View.GONE);
                //Toast.makeText(context,"Load error",Toast.LENGTH_LONG).show();
            }
        }
    }

    /**
     * Loading avatar from server (request)
     */
    private class LoadAvatarAsync extends AsyncTask<ImageClassCur, Void, ImageClassCur> {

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
        protected void onPreExecute() {
        }

        @Override
        protected void onProgressUpdate(Void... values) {
        }
    }
}
