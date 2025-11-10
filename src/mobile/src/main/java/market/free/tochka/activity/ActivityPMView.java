package market.free.tochka.activity;

import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.stfalcon.chatkit.messages.MessageInput;
import com.stfalcon.chatkit.messages.MessagesList;
import com.stfalcon.chatkit.messages.MessagesListAdapter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import market.free.tochka.R;
import market.free.tochka.tools.UserPersistentStorage;
import market.free.tochka.viewmodels.ChatMessage;
import market.free.tochka.viewmodels.ChatUser;
import market.free.tochka.helpers.BitmapCaptcha;
import market.free.tochka.helpers.ImageClassCur;
import market.free.tochka.helpers.OpenKeychainIntents;
import market.free.tochka.models.PrivateMessage;
import market.free.tochka.stores.UserAvatarSyncStore;

import static market.free.tochka.tools.BottomMenuHelper.initBottomMenu;
import static market.free.tochka.tools.Debug.log;
import static market.free.tochka.tools.FileSystem.readStringConfig;
import static market.free.tochka.tools.Images.addRoundedCorners;
import static market.free.tochka.tools.Strings.stringToDate;
import static market.free.tochka.tools.Theming.applyTheme;
import static market.free.tochka.tools.UIHelper.addKeyboardListener;
import static market.free.tochka.tools.UIHelper.checkSecuredActivity;
import static market.free.tochka.tools.UIHelper.setupNonScreenShot;


/**
 * Activity showing current private dialog
 */
public class ActivityPMView extends AppCompatActivity {

    Context cnt;
    String uuid, title, status;
    TextView tvUuid, tvTitle, tvStatus;
    EditText edCapthca;
    PrivateMessage[] tm = null;
    MessagesListAdapter<ChatMessage> adapter;
    ChatMessage chatMessageAdd;
    String name_shop;
    String captcha;
    private List<ChatMessage> chatHistory;
    private MessageInput input;
    private MessagesList messagesList;
    private TextView messageSend;
    private Integer currentChatMsg = 0;
    private String curUser = "";
    private String lastMessage = "";
    private String txid;
    private ImageView chatSecuredButton;
    private Boolean chatSecuredState;
    private Timer timer;
    private TimerTask timerTask;
    private ImageView imgCapthca;
    private Bitmap img;

    RelativeLayout loader, mainContent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setupNonScreenShot(this);

        setContentView(R.layout.activity_pmview);

        ActivityStart.workData.setCurrentActivity(this.getClass().toString());

        cnt = getApplicationContext();

        loader = findViewById(R.id.linlaHeaderProgress);
        mainContent = findViewById(R.id.mainContent);

        tvTitle = findViewById(R.id.pmNick);
        tvStatus = findViewById(R.id.pmLastSeen);
        //imgCapthca = findViewById(R.id.captcha);
        //edCapthca = findViewById(R.id.ticketCaptcha);

        if (getIntent().getExtras() != null) {
            //uuid = getIntent().getExtras().getString("uuid");
            title = getIntent().getExtras().getString("login");
            //status = getIntent().getExtras().getString("status");

            tvTitle.setText("@" + title);
            //tvStatus.setText(status);
            setTitle("PM with " + title);
        }

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        initBottomMenu(this, "");

        overridePendingTransition(R.anim.fadeout, R.anim.fadein);

        // setup chat

        messagesList = findViewById(R.id.messagesList);

        messageSend = findViewById(R.id.chatSendMessage);

        input = findViewById(R.id.chatInput);
        input.setInputListener(input1 -> {
            messageSend.setVisibility(View.VISIBLE);
            input.setVisibility(View.GONE);
            String msg = input1.toString();
            if (msg.length() > 0) {
                new SendPrivateMessageAsync().execute(msg);
            } else {
                messageSend.setVisibility(View.GONE);
                input.setVisibility(View.VISIBLE);
                Toast.makeText(cnt, "Send error", Toast.LENGTH_SHORT).show();
                log("error send");
            }
            //edCapthca.setText("");
            //imgCapthca.setImageBitmap(null);
            //new LongOperationCaptcha().execute();
            return true;
        });

        messageSend.setHeight(input.getHeight());
        messageSend.setGravity(Gravity.CENTER_VERTICAL | Gravity.CENTER_HORIZONTAL);

        //new LongOperationCaptcha().execute();
        new UpdateDialogAsync().execute();
        try {
            timer = new Timer();
            timerTask = new TimerTask() {
                @Override
                public void run() {
                    new UpdateDialogAsync().execute();
                }
            };
            timer.schedule(timerTask, 15000, 15000);
        } catch (Exception ignored) {

        }

        ImageView imageAvatar = findViewById(R.id.imgShopAvatar); //TODO fix it with image
        ImageClassCur avd = new ImageClassCur();
        avd.curImgView = imageAvatar;
        avd.curName = title;
        new LoadAvatarAsync().execute(avd);

        addKeyboardListener(this, R.id.mainContent);

        loader.setVisibility(View.VISIBLE);
        mainContent.setVisibility(View.GONE);

        applyTheme(this, null, cnt);
    }

    private void loadDummyHistory() {
        List<ChatMessage> chatHistory = new ArrayList<>();

        for (PrivateMessage privateMessage : tm) {
            try {
                String id = privateMessage.getSender().getUsername().equals(ActivityStart.workData.getLogin()) == true ? "0" : "1";
                ChatUser cUsr = new ChatUser(id, privateMessage.getSender().getUsername(), "", false);
                Date dt = stringToDate(privateMessage.getCreated_at());
                ChatMessage msg = new ChatMessage(id, cUsr, privateMessage.getText(), dt);
                chatHistory.add(msg);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        currentChatMsg = tm.length;

        adapter = new MessagesListAdapter<>("0", null);
        adapter.setOnMessageClickListener(message -> {
            //log("message clicked");
            if (message.getId().equals("1")) {
                try {
                    Intent intent = new Intent(OpenKeychainIntents.DECRYPT_DATA);
                    intent.putExtra(OpenKeychainIntents.EXTRA_DATA, message.getText());
                    startActivity(intent);
                } catch (ActivityNotFoundException e) {
                    Toast.makeText(cnt, "Activity not found!", Toast.LENGTH_LONG).show();
                }
            }
        });
        adapter.setOnMessageLongClickListener(message -> {
            ClipboardManager clipboard = (ClipboardManager) cnt.getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("message", message.getText());
            clipboard.setPrimaryClip(clip);
            Toast.makeText(cnt, getString(R.string.chat_toast_message_copied_encrypted_msg), Toast.LENGTH_LONG).show();
        });
        messagesList.setAdapter(adapter);

        displayMessage(chatHistory);
    }

    /**
     * Display message.
     *
     * @param chatHistory the chat history
     */
    public void displayMessage(List<ChatMessage> chatHistory) {
        Collections.reverse(chatHistory);
        adapter.addToEnd(chatHistory, false);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                onBackPressed();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    @Override
    public void onBackPressed() {
        Intent intentApp = new Intent(getApplicationContext(), ActivityPMList.class);
        startActivity(intentApp);
        finish();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        checkSecuredActivity(this);
    }

    /**
     * Send private message query.
     */
    private class SendPrivateMessageAsync extends AsyncTask<String, Void, Boolean> {
        @Override
        protected Boolean doInBackground(String... params) {
            String messageText = params[0];
            if (TextUtils.isEmpty(messageText)) {
                return false;
            }
            try {
                lastMessage = messageText;
                if (ActivityStart.APIClient.sendPrivateMessage(title, messageText, "", "")) {
                    tm = ActivityStart.APIClient.listPrivateMessaged(title);
                    //MessagesThread chatTR = ActivityStart.APIClient.sendTicketMessage(uuid,messageText);
                    //writeStringConfig(context,"cur_msgt",chatTR.getMessages().toString());
                }
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
            return true;
        }

        @Override
        protected void onPostExecute(Boolean result) {
            if (result) {
                loadDummyHistory();
            } else {
                Toast.makeText(cnt, "Error send", Toast.LENGTH_LONG).show();
            }
            messageSend.setVisibility(View.GONE);
            input.setVisibility(View.VISIBLE);
        }

        @Override
        protected void onPreExecute() {
        }

        @Override
        protected void onProgressUpdate(Void... values) {
        }
    }

    private class UpdateDialogAsync extends AsyncTask<Void, Void, Boolean> {
        @Override
        protected Boolean doInBackground(Void... params) {
            try {
                tm = ActivityStart.APIClient.listPrivateMessaged(title);
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
            return true;
        }

        @Override
        protected void onPostExecute(Boolean result) {
            if (result) {
                loader.setVisibility(View.GONE);
                mainContent.setVisibility(View.VISIBLE);
                loadDummyHistory();
            } else {
                log("error loading chat");
            }
        }

        @Override
        protected void onPreExecute() {
        }

        @Override
        protected void onProgressUpdate(Void... values) {
        }
    }

    /**
     * Loading captcha from server (request)
     */
    private class LoadingCaptchaAsync extends AsyncTask<Void, Void, Boolean> {

        @Override
        protected Boolean doInBackground(Void... params) {
            try {
                UserPersistentStorage.updateWalletInfo(cnt);
                captcha = readStringConfig(cnt, "w_captcha");
                BitmapCaptcha bitmapCaptcha = ActivityStart.APIClient.getCaptcha(captcha);
                img = bitmapCaptcha.captcha;
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
            return true;
        }

        @Override
        protected void onPostExecute(Boolean result) {
            if (result) {
                imgCapthca.setImageBitmap(img);
            } else {
                new LoadingCaptchaAsync().execute();
            }
        }

        @Override
        protected void onPreExecute() {
        }

        @Override
        protected void onProgressUpdate(Void... values) {
        }
    }

    /**
     * Loading avatar from server (request)
     */
    private class LoadAvatarAsync extends AsyncTask<ImageClassCur, Void, ImageClassCur> {
        @Override
        protected ImageClassCur doInBackground(ImageClassCur... params) {
            String path = params[0].curName;
            params[0].curBitmap = UserAvatarSyncStore.getInstance().getImageUserAvatar(path);
            return params[0];
        }

        @Override
        protected void onPostExecute(final ImageClassCur result) {
            try {
                result.curImgView.setImageBitmap(addRoundedCorners(result.curBitmap, 5));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        @Override
        protected void onPreExecute() {
        }

        @Override
        protected void onProgressUpdate(Void... values) {
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        timer.cancel();
        finishAffinity();
    }
}
