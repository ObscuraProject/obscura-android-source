package market.free.tochka.models;

import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;


public class APIRegistrationResponse {

    public APISession getApiSession() {
        return api_session;
    }

    @Nullable
    public String getError() {
        return error;
    }


    @SerializedName("api_session")
    APISession api_session;

    @Nullable
    @SerializedName("error")
    String error;
}
