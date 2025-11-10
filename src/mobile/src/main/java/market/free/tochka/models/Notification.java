package market.free.tochka.models;

import com.google.gson.annotations.SerializedName;

public class Notification {
    public String getUuid() {
        return uuid;
    }

    public String getNew_private_messages() {
        return new_private_messages;
    }

    public String getNew_transaction_messages() {
        return new_transaction_messages;
    }

    public String getNew_transactions() {
        return new_transactions;
    }

    @SerializedName("uuid")
    String uuid;

    @SerializedName("new_private_messages")
    String new_private_messages;

    @SerializedName("new_transactions")
    String new_transactions;

    @SerializedName("new_transaction_messages")
    String new_transaction_messages;
}
