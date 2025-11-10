package market.free.tochka.models;

import com.google.gson.annotations.SerializedName;

public class TransactionQuery {

    public MessagesThread getMessagesThread() {
        return messagesThread;
    }

    public Transaction getTransaction() {
        return transaction;
    }

    @SerializedName("thread")
    MessagesThread messagesThread;

    @SerializedName("transaction")
    Transaction transaction;
}
