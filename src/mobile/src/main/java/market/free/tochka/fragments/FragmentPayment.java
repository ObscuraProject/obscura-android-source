package market.free.tochka.fragments;

import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.stfalcon.chatkit.messages.MessageInput;
import com.stfalcon.chatkit.messages.MessagesList;
import com.stfalcon.chatkit.messages.MessagesListAdapter;

import net.kibotu.pgp.Pgp;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import market.free.tochka.activity.ActivityPayment;
import market.free.tochka.activity.ActivityStart;
import market.free.tochka.activity.ActivityTicketCreate;
import market.free.tochka.helpers.ImageClassCur;
import market.free.tochka.helpers.OpenKeychainIntents;
import market.free.tochka.models.MessagesThread;
import market.free.tochka.viewmodels.ChatMessage;
import market.free.tochka.viewmodels.ChatUser;
import market.free.tochka.models.Store;
import market.free.tochka.models.Transaction;
import market.free.tochka.R;
import market.free.tochka.models.TransactionQuery;
import market.free.tochka.stores.UserAvatarSyncStore;

import static market.free.tochka.tools.Debug.log;
import static market.free.tochka.tools.FileSystem.readStringConfig;
import static market.free.tochka.tools.FileSystem.writeStringConfig;
import static market.free.tochka.tools.Strings.stringToDate;
import static market.free.tochka.tools.Theming.applyTheme;
import static market.free.tochka.tools.UIHelper.findViews;
import static market.free.tochka.tools.UIHelper.displayCryptoAddressQRCode;

/**
 * Fragment payment.
 */
public class FragmentPayment extends Fragment {
    public static final String ARG_PAGE = "ARG_PAGE";

    private int mPage;
    Transaction pitem;
    Store store = null;

    private Timer timer;
    private TimerTask timerTask;

    private Context cnt;

    /////////////////////////chat block////////////////////////////////
    //private EditText messageET;
    private ListView messagesContainer;

//private ImageView sendBtn;
    MessagesListAdapter<ChatMessage> adapter;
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

    ChatMessage chatMessageAdd;

    String name_shop;

    ///////////////////////////////////////////////////////////////////////

    /**
     * New instance fragment payment.
     *
     * @param page the page
     * @return the fragment payment
     */
    public static FragmentPayment newInstance(int page) {
        Bundle args = new Bundle();
        args.putInt(ARG_PAGE, page);
        FragmentPayment fragment = new FragmentPayment();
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
        final View view = inflater.inflate(R.layout.tab_payment_header, container, false);
        findViews(view, container.getContext());
        applyTheme(null, view,cnt);
        try {
            pitem = ((ActivityPayment)getActivity()).pItem;//ActivityStart.workData.getpItem();
        } catch (Exception e) {
            e.printStackTrace();
        }
        if(pitem!=null) {
            view.post(() -> {
                int width;
                if (container != null) {
                    width = container.getWidth();
                } else {
                    width = view.getWidth();
                }
                displayCryptoAddressQRCode(view, pitem.getUuid(), width, R.id.patmentWalletQrCode);
            });

            TextView paymentAll = view.findViewById(R.id.paymentAll);
            paymentAll.setText(pitem.getAmount() + " IN " + pitem.getType());

            TextView paymentAddress = view.findViewById(R.id.paymentAddress);
            paymentAddress.setText(pitem.getUuid());

            TextView paymentAmount = view.findViewById(R.id.paymentAmount);
            paymentAmount.setText(pitem.getAmount());

            TextView paymentDateUpdate = view.findViewById(R.id.paymentDateUpdate);
            StringBuilder paymentDate = new StringBuilder();
            for(int i=0;i<pitem.getTransactionStatus().length;i++){
                paymentDate.append(pitem.getTransactionStatus()[i].getRealTime());
                if(i!=(pitem.getTransactionStatus().length-1)) paymentDate.append("\n");

            }
            paymentDateUpdate.setText(paymentDate.toString());
//            JSONArray jar;
//            try {
//                jar = new JSONArray(pitem.getCurrentPaymentStatus());
//                paymentDateUpdate.setText(jar.getJSONObject(0).getString("UpdatedAt"));
//            } catch (Exception e) {
//
//            }

            TextView paymentStatus = view.findViewById(R.id.paymentStatus);
            StringBuilder statusPaymentTxt = new StringBuilder();
            for(int i=0;i<pitem.getTransactionStatus().length;i++){
                statusPaymentTxt.append(pitem.getTransactionStatus()[i].getStatus());
                if(i!=(pitem.getTransactionStatus().length-1)) statusPaymentTxt.append("\n");

            }
            paymentStatus.setText(statusPaymentTxt.toString());
            //try {
            //    jar = new JSONArray(pitem.getCurrentPaymentStatus());
            //    paymentStatus.setText(jar.getJSONObject(0).getString("status"));
            //} catch (Exception e) {
//
//            }
            Button createTicket =  view.findViewById(R.id.paymentButtonTicket);
            createTicket.setOnClickListener(v -> {
                Intent intent = new Intent(getContext(), ActivityTicketCreate.class);
                getContext().startActivity(intent);
            });

        }else{
            Toast.makeText(container.getContext(),"Error loading data", Toast.LENGTH_LONG).show();
            getActivity().finish();
        }
        return view;
    }

    private View createPage2(@NonNull LayoutInflater inflater,final ViewGroup container){
        final View view = inflater.inflate(R.layout.tab_payment_chat, container, false);
        findViews(view, container.getContext());
        applyTheme(null, view,cnt);
        chatSecuredButton = view.findViewById(R.id.chatSecuredButton);
        chatSecuredState = false;
        chatSecuredButton.setOnClickListener((View v) -> {
            log("test: "+chatSecuredState);
            chatSecuredState = !chatSecuredState;
            if(chatSecuredState){
                chatSecuredButton.setImageResource(R.drawable.ic_lock_outline_black_24dp);
            }else{
                chatSecuredButton.setImageResource(R.drawable.ic_lock_open_black_24dp);
            }
        });

        messagesList = view.findViewById(R.id.messagesList);

        messageSend = view.findViewById(R.id.chatSendMessage);

        input = view.findViewById(R.id.chatInput);
        input.setInputListener(input1 -> {
            messageSend.setVisibility(View.VISIBLE);
            input.setVisibility(View.GONE);
            String msg = input1.toString();
            if(chatSecuredState){
                try {
                    Pgp.setPublicKey(store.getPgp());
                    msg = Pgp.encrypt(msg);
                }catch (Exception e){
                    e.printStackTrace();
                    msg = "";
                }
            }
            if (msg.length()>0) {
                new RequestSendPMToChatAsync().execute(msg);
            }else{
                messageSend.setVisibility(View.GONE);
                input.setVisibility(View.VISIBLE);
                Toast.makeText(cnt,"Send error",Toast.LENGTH_SHORT).show();
                log("error send");
            }
            return true;
        });

        messageSend.setHeight(input.getHeight());
        messageSend.setGravity(Gravity.CENTER_VERTICAL | Gravity.CENTER_HORIZONTAL);

        name_shop = readStringConfig(container.getContext(),"cur_shopname");
        ((TextView)view.findViewById(R.id.chatShopName)).setText("@"+name_shop);

        ImageClassCur avd = new ImageClassCur();
        avd.curImgView = view.findViewById(R.id.imgShopAvatar);
        avd.curName = name_shop;
        new RequestAvatarAsync().execute(avd);

        loadDummyHistory();

        try{
            timer = ((ActivityPayment)getActivity()).getTimer();
            timerTask = new TimerTask() {
                @Override
                public void run() {
                    new RequestUpdatePaymentDataAsync().execute();
                }
            };
            timer.schedule(timerTask, 15000, 15000);
        }catch (Exception ignored){

        }

        return view;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,final ViewGroup container,
                                       Bundle savedInstanceState) {

        curUser = ActivityStart.workData.getLogin();
        txid = readStringConfig(container.getContext(), "cur_txid");

        switch (mPage){
            case 1:
                return createPage1(inflater,container);
            case 2:
                return createPage2(inflater,container);
        }

        return null;
    }

    ///////////////////////////////////////////////////chat block ///////////////////////////////////////////////////

    /**
     * Display message.
     *
     * @param chatHistory the chat history
     */
    public void displayMessage(List<ChatMessage> chatHistory) {
        Collections.reverse(chatHistory);
        adapter.addToEnd( chatHistory,false);
    }


    private void loadDummyHistory(){
        List<ChatMessage> chatHistory = new ArrayList<>();

        String json = readStringConfig(cnt,"cur_msgt");
        try {
            JSONArray jas = new JSONArray(json);

            for (int i = 0; i < jas.length(); i++) {
                try {
                    String id = jas.getJSONObject(i).getJSONObject("sender").getString("username").equals(curUser) == true ? "0" : "1";
                    ChatUser cUsr = new ChatUser(id,jas.getJSONObject(i).getJSONObject("sender").getString("username"),"",false);
                    Date dt = stringToDate(jas.getJSONObject(i).getString("created_at"));
                    ChatMessage msg = new ChatMessage(id,cUsr,jas.getJSONObject(i).getString("title") +"" + jas.getJSONObject(i).getString("text"), dt);
                    chatHistory.add(msg);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            currentChatMsg = jas.length();
        }catch (Exception e){
            e.printStackTrace();
        }

        adapter = new MessagesListAdapter<>("0", null);
        adapter.setOnMessageClickListener(message -> {
            //log("message clicked");
            if(message.getId().equals("1")){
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
            Toast.makeText(cnt,getString(R.string.chat_toast_message_copied_encrypted_msg), Toast.LENGTH_LONG).show();
        });
        messagesList.setAdapter(adapter);

        displayMessage(chatHistory);
    }

    /**
     * Request to send private message to payment async.
     */
    private class RequestSendPMToChatAsync extends AsyncTask<String, Void, Boolean> {
        @Override
        protected Boolean doInBackground(String... params) {
            String messageText = params[0];
            if (TextUtils.isEmpty(messageText)) {
                return false;
            }
            try {
                lastMessage = messageText;
                MessagesThread chatTR = ActivityStart.APIClient.sendTransactionChatMessage(txid, messageText);
                writeStringConfig(cnt,"cur_msgt",chatTR.getMessages().toString());
            }catch (Exception e){
                e.printStackTrace();
                return false;
            }
            return true;
        }

        @Override
        protected void onPostExecute(Boolean result) {
            if(result) {
                loadDummyHistory();
            }else{
                Toast.makeText(cnt,"Error send",Toast.LENGTH_LONG).show();
                log("error add message, object null");
            }
            messageSend.setVisibility(View.GONE);
            input.setVisibility(View.VISIBLE);
        }

        @Override
        protected void onPreExecute() {}

        @Override
        protected void onProgressUpdate(Void... values) {}
    }

    /**
     * Request all data from payment async
     */
    private class RequestUpdatePaymentDataAsync extends AsyncTask<Void, Void, Boolean> {
        @Override
        protected Boolean doInBackground(Void... params) {
            try {
                TransactionQuery payment = ActivityStart.APIClient.getTransaction(txid);
                if (store == null){
                    store = ActivityStart.APIClient.store(name_shop).getStore();
                }
                writeStringConfig(cnt,"cur_msgt",payment.getMessagesThread().getMessages().toString());
            }catch (Exception e){
                e.printStackTrace();
                return false;
            }
            return true;
        }

        @Override
        protected void onPostExecute(Boolean result) {
            if(result) {
                loadDummyHistory();
            }else{
                log("error loading chat");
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

        @Override
        protected void onPreExecute() {}

        @Override
        protected void onProgressUpdate(Void... values) {}
    }
}