package market.free.tochka.models;

import com.google.gson.annotations.SerializedName;

public class ItemPackage {
    public Integer getScore() {
        return score;
    }

    public String getCountry_shipping_from() {
        return country_shipping_from;
    }

    public String getCountry_shipping_to() {
        return country_shipping_to;
    }

    public String getHash() {
        return hash;
    }

    public String getPackage_name() {
        return package_name;
    }

    public String getPrice_usd() {
        return price_usd;
    }

    public String getType() {
        return type;
    }

    public String getUuid() {
        return uuid;
    }

    @SerializedName("uuid")
    String uuid;

    @SerializedName("package_name")
    String package_name;

    @SerializedName("country_shipping_from")
    String country_shipping_from;

    @SerializedName("country_shipping_to")
    String country_shipping_to;

    @SerializedName("price_usd")
    String price_usd;

    @SerializedName("hash")
    String hash;

    @SerializedName("score")
    Integer score;

    @SerializedName("type")
    String type;
}
