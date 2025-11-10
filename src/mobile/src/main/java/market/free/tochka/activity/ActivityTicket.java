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
import market.free.tochka.helpers.OpenKeychainIntents;
import market.free.tochka.models.PrivateMessage;
import market.free.tochka.models.Tickets;

import static market.free.tochka.tools.BottomMenuHelper.initBottomMenu;
import static market.free.tochka.tools.Debug.log;
import static market.free.tochka.tools.FileSystem.readStringConfig;
import static market.free.tochka.tools.Strings.stringToDate;
import static market.free.tochka.tools.Theming.applyTheme;
import static market.free.tochka.tools.UIHelper.addKeyboardListener;
import static market.free.tochka.tools.UIHelper.checkSecuredActivity;
import static market.free.tochka.tools.UIHelper.setupNonScreenShot;

/**
 * Activity showing current ticket dialog.
 */
public class ActivityTicket extends AppCompatActivity {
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setupNonScreenShot(this);

        setContentView(R.layout.activity_ticket);

        ActivityStart.workData.setCurrentActivity(this.getClass().toString());

        cnt = getApplicationContext();

        tvTitle = findViewById(R.id.ticketTitle);
        tvStatus = findViewById(R.id.ticketStatus);
        //imgCapthca = findViewById(R.id.captcha);
        //edCapthca = findViewById(R.id.ticketCaptcha);

        if (getIntent().getExtras() != null) {
            uuid = getIntent().getExtras().getString("uuid");
            title = getIntent().getExtras().getString("title");
            status = getIntent().getExtras().getString("status");

            tvTitle.setText(title);
            tvStatus.setText(status);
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
                new SendMessageToChatAsync().execute(msg);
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
        new RequestDataFromTicketAsync().execute();
        try {
            timer = new Timer();
            timerTask = new TimerTask() {
                @Override
                public void run() {
                    new RequestDataFromTicketAsync().execute();
                }
            };
            timer.schedule(timerTask, 15000, 15000);
        } catch (Exception ignored) {

        }

        addKeyboardListener(this, R.id.defaultBackgroundRelative);

        applyTheme(this, null, cnt);
    }

    private void loadDummyHistory() {
        List<ChatMessage> chatHistory = new ArrayList<>();

        for (PrivateMessage ticketMessages : tm) {
            try {
                String id = ticketMessages.getSender().getUsername().equals(ActivityStart.workData.getLogin()) == true ? "0" : "1";
                ChatUser cUsr = new ChatUser(id, ticketMessages.getSender().getUsername(), "", false);
                Date dt = stringToDate(ticketMessages.getCreated_at());
                ChatMessage msg = new ChatMessage(id, cUsr, ticketMessages.getText(), dt);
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
        Intent intentApp = new Intent(getApplicationContext(), ActivityTicketsList.class);
        startActivity(intentApp);
        finish();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        checkSecuredActivity(this);
    }

    /**
     * Send message to dialog async. (request)
     */
    private class SendMessageToChatAsync extends AsyncTask<String, Void, Boolean> {
        @Override
        protected Boolean doInBackground(String... params) {
            String messageText = params[0];
            if (TextUtils.isEmpty(messageText)) {
                return false;
            }
            try {
                lastMessage = messageText;
                if (ActivityStart.APIClient.sendTicketMessage(uuid, messageText, "", "")) {
                    //ActivityStart.APIClient.sendTicketMessage(uuid,messageText,captcha,edCapthca.getText().toString());
                    Tickets ticket = ActivityStart.APIClient.openTicket(uuid);
                    tm = ticket.getMessages();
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

    /**
     * Request data from ticket async (chat data)
     */
    private class RequestDataFromTicketAsync extends AsyncTask<Void, Void, Boolean> {
        @Override
        protected Boolean doInBackground(Void... params) {
            try {
                Tickets ticket = ActivityStart.APIClient.openTicket(uuid);
                tm = ticket.getMessages();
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
     * Loading captcha image from server async.
     */
    private class RequestCaptchaAsync extends AsyncTask<Void, Void, Boolean> {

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
                new RequestCaptchaAsync().execute();
            }
        }

        @Override
        protected void onPreExecute() {
        }

        @Override
        protected void onProgressUpdate(Void... values) {
        }
    }
}
