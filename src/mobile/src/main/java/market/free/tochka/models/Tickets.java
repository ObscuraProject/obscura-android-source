package market.free.tochka.models;

import com.google.gson.annotations.SerializedName;

public class Tickets {

    @SerializedName("uuid")
    String uuid;

    @SerializedName("title")
    String title;

    @SerializedName("current_status")
    String current_status;

    @SerializedName ("messages")
    PrivateMessage[] messages;

    @SerializedName("updated_at_str")
    String updated_at_str;

    public String getUuid() {
        return uuid;
    }

    public String getCurrentStatus() {
        return current_status;
    }

    public String getTitle() {
        return title;
    }

    public PrivateMessage[] getMessages() {
        return messages;
    }

    public String getUpdatedAtStr() {
        return updated_at_str;
    }

}
