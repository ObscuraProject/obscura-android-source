package market.free.tochka.models;

import com.google.gson.annotations.SerializedName;

public class PrivateMessage {
    public String getUuid() {
        return uuid;
    }

    public String getCreated_at() {
        return created_at;
    }

    public String getText() {
        return text;
    }

    public User getSender() {
        return sender;
    }

    @SerializedName("uuid")
    String uuid;

    @SerializedName("text")
    String text;

    @SerializedName("created_at")
    String created_at;

    @SerializedName("sender")
    User sender;
}
