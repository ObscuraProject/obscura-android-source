package market.free.tochka.models;

import com.google.gson.annotations.SerializedName;

public class APISession {
    public String getEndDate() {
        return endDate;
    }

    public String getToken() {
        return token;
    }

    public boolean is2FACompleted() {
        return is2FACompleted;
    }

    public boolean is2FASession() {
        return is2FASession;
    }

    @SerializedName("token")
    String token;

    @SerializedName("end_date")
    String endDate;

    @SerializedName("is_2fa_session")
    boolean is2FASession;

    @SerializedName("is_2fa_completed")
    boolean is2FACompleted;
}
