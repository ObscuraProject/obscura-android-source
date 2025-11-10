package market.free.tochka.models;

import com.google.gson.JsonArray;
import com.google.gson.annotations.SerializedName;


public class Transaction {

    @SerializedName("amount")
    String amount;

    @SerializedName("buyer_username")
    String buyer_username;

    @SerializedName("created_at")
    String createdAt;

    @SerializedName("current_shipping_status")
    String currentShippingStatus;

    @SerializedName("current_status")
    String currentStatus;

    @SerializedName("description")
    String description;

    @SerializedName("number_of_messages")
    String numberOfMessages;

    @SerializedName("type")
    String type;

    @SerializedName("updated_at")
    String updatedAt;

    @SerializedName("uuid")
    String uuid;

    @SerializedName("updated_at_string")
    String updatedAtString;

    @SerializedName("created_at_string")
    String createdAtString;

    @SerializedName("storename")
    String storeName;

    @SerializedName("image")
    String image;

    @SerializedName("current_payment_status")
    String currentPaymentStatus;

    @SerializedName("transaction_status")
    TransactionStatus[] transactionStatus;

    @SerializedName("shipping_status")
    JsonArray shippingStatus;

    public String getDescription() {
        return description;
    }

    public String getBuyerUsername() {
        return buyer_username;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getCreatedAtString() {
        return createdAtString;
    }

    public String getCurrentShippingStatus() {
        return currentShippingStatus;
    }

    public String getCurrentStatus() {
        return currentStatus;
    }

    public String getNumberOfMessages() {
        return numberOfMessages;
    }

    public String getType() {
        return type;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public String getUpdatedString() {
        return updatedAtString;
    }

    public String getStoreName() {
        return storeName;
    }

    public String getImage() {
        return image;
    }

    public String getCurrentPaymentStatus() {
        return currentPaymentStatus;
    }

    public String getAmount() {
        return amount;
    }

    public String getUuid() {
        return uuid;
    }

    public TransactionStatus[] getTransactionStatus() {
        return transactionStatus;
    }

    public JsonArray getShippingStatus() {
        return shippingStatus;
    }
}
