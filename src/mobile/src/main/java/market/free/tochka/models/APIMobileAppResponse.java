package market.free.tochka.models;

import com.google.gson.annotations.SerializedName;

public class APIMobileAppResponse {

    public String getChangeset() {
        return changeset;
    }

    public String getCurrent_version() {
        return current_version;
    }

    @SerializedName("version")
    String current_version;

    @SerializedName("changeset")
    String changeset;
}
