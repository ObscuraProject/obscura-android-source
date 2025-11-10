package market.free.tochka.models;

import com.google.gson.JsonArray;
import com.google.gson.annotations.SerializedName;

public class MessagesThread {
    public String getUuid() {
        return uuid;
    }

    public Boolean getIsRead() {
        return is_read;
    }

    public Integer getNumberOfMessages() {
        return number_of_messages;
    }

    public String getDisplay_username() {
        return diplay_username;
    }

    public String getLastRead() {
        return last_read;
    }

    public String getLast_updated() {
        return last_updated;
    }

    public String getLastUpdatedStr() {
        return last_updated_str;
    }

    public String getReceiverUsername() {
        return receiver_username;
    }

    public String getSenderUsername() {
        return sender_username;
    }

    public JsonArray getMessages() {
        return messages;
    }

    @SerializedName("uuid")
    String uuid;

    @SerializedName("last_updated")
    String last_updated;

    @SerializedName("last_read")
    String last_read;

    @SerializedName("number_of_messages")
    Integer number_of_messages;

    @SerializedName("sender_username")
    String sender_username;

    @SerializedName("receiver_username")
    String receiver_username;

    @SerializedName("last_updated_str")
    String last_updated_str;

    @SerializedName("diplay_username")
    String diplay_username;

    @SerializedName("is_read")
    Boolean is_read;

    @SerializedName("messages")
    JsonArray messages;
}
