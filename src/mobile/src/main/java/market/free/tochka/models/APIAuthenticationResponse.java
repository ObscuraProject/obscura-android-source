package market.free.tochka.models;

import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;


public class APIAuthenticationResponse {

    public APISession getApiSession() {
        return apiSession;
    }

    @Nullable
    public String getError() {
        return error;
    }

    @Nullable
    public String getSecretText() {
        return secretText;
    }

    @SerializedName("api_session")
    APISession apiSession;

    @Nullable
    @SerializedName("secret_text")
    String secretText;

    @Nullable
    @SerializedName("error")
    String error;
}
