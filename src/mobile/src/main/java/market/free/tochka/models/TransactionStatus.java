package market.free.tochka.models;

import com.google.gson.annotations.SerializedName;

import market.free.tochka.tools.Strings;

public class TransactionStatus {
    public Integer getID() {
        return ID;
    }

    public String getAmount() {
        return amount;
    }

    public String getComment() {
        return comment;
    }

    public String getCreatedAt() {
        return CreatedAt;
    }

    public String getStatus() {
        return status;
    }

    public String getTime() {
        return time;
    }

    public String getUpdatedAt() {
        return UpdatedAt;
    }

    public String getRealTime(){
        return Strings.DateToString(Strings.stringToDate(time));
    }

    @SerializedName("ID")
    Integer ID;

    @SerializedName("CreatedAt")
    String CreatedAt;

    @SerializedName("UpdatedAt")
    String UpdatedAt;

    @SerializedName("time")
    String time;

    @SerializedName("amount")
    String amount;

    @SerializedName("status")
    String status;

    @SerializedName("comment")
    String comment;
}
