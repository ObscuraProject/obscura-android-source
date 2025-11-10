package market.free.tochka.models;

import com.google.gson.annotations.SerializedName;

public class CurrencyRates {

    public CurrencyRate getUSD() {
        return USD;
    }

    @SerializedName("USD")
    CurrencyRate USD;
}
