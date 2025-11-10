package market.free.tochka.models;

import com.google.gson.annotations.SerializedName;

public class WalletEthWallet {
    public String getUpdatedAt() {
        return updated_at;
    }

    public String getPublicKey() {
        return public_key;
    }

    @SerializedName("public_key")
    String public_key;

    @SerializedName("updated_at")
    String updated_at;
}
