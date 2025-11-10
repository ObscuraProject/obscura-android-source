package market.free.tochka.models;

import com.google.gson.annotations.SerializedName;

public class WalletBtcWallet {

    public String getCreatedAt() {
        return created_at;
    }

    public String getPublic_key() {
        return public_key;
    }

    public String getUpdatedAt() {
        return updated_at;
    }

    @SerializedName("public_key")
    String public_key;

    @SerializedName("created_at")
    String created_at;

    @SerializedName("updated_at")
    String updated_at;
}
