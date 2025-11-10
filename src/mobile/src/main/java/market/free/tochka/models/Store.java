package market.free.tochka.models;

import com.google.gson.JsonArray;
import com.google.gson.annotations.SerializedName;

public class Store {

    public RatingReview[] getRating_reviews() {
        return rating_reviews;
    }

    public Integer getLevel() {
        return level;
    }

    public JsonArray getShipping_options() {
        return shipping_options;
    }

    //public JsonArray getWarnings() {
    //    return warnings;
    //}

    public String getStoreRateString(){
        Integer sum = 0;
        if(rating_reviews.length==0)return "0";
        for (RatingReview rating_review : rating_reviews) {
            sum += rating_review.sellerScore;
        }
        return String.format("%.2f",(float)sum/rating_reviews.length);
    }

    public String getLast_login_date() {
        return last_login_date;
    }

    public String getLong_description() {
        return long_description;
    }

    public String getPgp() {
        return pgp;
    }

    public String getRegistration_date() {
        return registration_date;
    }

    public String getShort_description() {
        return short_description;
    }

    public boolean isIs_allowed_to_sell() {
        return is_allowed_to_sell;
    }

    public boolean isIs_bronze_account() {
        return is_bronze_account;
    }

    public boolean isIs_free_account() {
        return is_free_account;
    }

    public boolean isIs_gold_account() {
        return is_gold_account;
    }

    public boolean isIs_on_vacation() {
        return is_on_vacation;
    }

    public boolean isIs_silver_account() {
        return is_silver_account;
    }

    public boolean isIs_suspended() {
        return is_suspended;
    }

    public boolean isIs_trusted() {
        return is_trusted;
    }

    public String getStorename() {
        return storename;
    }

    public Integer getVendor_level() {
        return vendor_level;
    }

    public Float getVendor_score() {
        return vendor_score;
    }

    public String getStore_description() {
        return store_description;
    }

    public boolean isVerification_required() {
        return verification_required;
    }

    public String getItemImagePath(){
        return "/item-image/"+this.uuid+"?size=300x300";
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    String uuid;

    @SerializedName("storename")
    String storename;

    @SerializedName("store_description")
    String store_description;

    @SerializedName("vendor_score")
    Float vendor_score;

    @SerializedName("vendor_level")
    Integer vendor_level;

    @SerializedName("short_description")
    String short_description;

    @SerializedName("long_description")
    String long_description;

    @SerializedName("pgp")
    String pgp;

    @SerializedName("is_suspended")
    boolean is_suspended;

    @SerializedName("is_trusted")
    boolean is_trusted;

    @SerializedName("is_allowed_to_sell")
    boolean is_allowed_to_sell;

    @SerializedName("is_on_vacation")
    boolean is_on_vacation;

    @SerializedName("is_gold_account")
    boolean is_gold_account;

    @SerializedName("is_bronze_account")
    boolean is_bronze_account;

    @SerializedName("is_silver_account")
    boolean is_silver_account;

    @SerializedName("is_free_account")
    boolean is_free_account;

    //@SerializedName("warnings")
    //JsonArray warnings;

    @SerializedName("verification_required")
    boolean verification_required;

    @SerializedName("rating_reviews")
    RatingReview[] rating_reviews;

    @SerializedName("shipping_options")
    JsonArray shipping_options;

    @SerializedName("last_login_date")
    String last_login_date;

    @SerializedName("registration_date")
    String registration_date;

    @SerializedName("level")
    Integer level;

}
