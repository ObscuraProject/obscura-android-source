package market.free.tochka.models;

import com.google.gson.annotations.SerializedName;

public class CurrencyRate {

    public Double getBTC() {
        return BTC;
    }

    public Double getETH() {
        return ETH;
    }

    @SerializedName("BTC")
    Double BTC;

    @SerializedName("ETH")
    Double ETH;
}
