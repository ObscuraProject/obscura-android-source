package market.free.tochka.models;

import com.google.gson.annotations.SerializedName;

public class StoreResponse {
    public Store getStore() {
        return store;
    }

    public Item[] getItems() {
        return items;
    }

    @SerializedName("store")
    Store store;

    @SerializedName("items")
    Item[] items;
}
