package market.free.tochka.models;

import com.google.gson.annotations.SerializedName;

public class WalletsSummary {

    @SerializedName("btc_balance")
    WalletBtcBalance btc_balance;

    @SerializedName("btc_wallet")
    WalletBtcWallet btc_wallet;

    @SerializedName("eth_balance")
    WalletEthBalance eth_balance;

    @SerializedName("eth_wallet")
    WalletEthWallet eth_wallet;

    @SerializedName("currency_rates")
    CurrencyRates currency_rates;

    @SerializedName("captcha_id")
    String captcha_id;

    public String getCaptchaId() {
        return captcha_id;
    }

    public WalletBtcBalance getBtcBalance() {
        return btc_balance;
    }

    public WalletBtcWallet getBtcWallet() {
        return btc_wallet;
    }

    public WalletEthBalance getEthBalance() {
        return eth_balance;
    }

    public WalletEthWallet getEthWallet() {
        return eth_wallet;
    }

    public CurrencyRates getCurrencyRates() {
        return currency_rates;
    }


}
