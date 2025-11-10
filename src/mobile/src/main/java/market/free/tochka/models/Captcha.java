package market.free.tochka.models;

import com.google.gson.annotations.SerializedName;

public class Captcha {
    public String getCaptchaId() {
        return captchaId;
    }

    public void setCaptchaId(String captchaId) {
        this.captchaId = captchaId;
    }

    @SerializedName("captcha_id")
    String captchaId;
}
