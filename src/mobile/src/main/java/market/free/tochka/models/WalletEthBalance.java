package market.free.tochka.models;

import com.google.gson.annotations.SerializedName;

public class WalletEthBalance {
    public Double getBalance() {
        return balance;
    }

    @SerializedName("balance")
    Double balance;
}
