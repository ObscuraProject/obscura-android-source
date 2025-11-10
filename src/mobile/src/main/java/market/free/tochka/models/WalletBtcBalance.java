package market.free.tochka.models;

import com.google.gson.annotations.SerializedName;

public class WalletBtcBalance {
    public Integer getUnconfirmedBalance() {
        return unconfirmed_balance;
    }

    public Double getBalance() {
        return balance;
    }

    @SerializedName("balance")
    Double balance;

    @SerializedName("unconfirmed_balance")
    Integer unconfirmed_balance;
}
