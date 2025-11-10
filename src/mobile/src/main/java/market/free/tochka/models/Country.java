package market.free.tochka.models;

import com.google.gson.annotations.SerializedName;

public class Country {
    public String getName() {
        return name;
    }

    @SerializedName("name_en")
    String name;
}
