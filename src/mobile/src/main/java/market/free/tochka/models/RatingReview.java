package market.free.tochka.models;

import com.google.gson.annotations.SerializedName;

public class RatingReview {

    public String getCreated_at() {
        return created_at;
    }

    public Integer getItemScore() {
        return itemScore;
    }

    public Integer getMarketplace_score() {
        return marketplace_score;
    }

    public Integer getSellerScore() {
        return sellerScore;
    }

    public String getItemReview() {
        return itemReview;
    }

    public String getMarketplace_review() {
        return marketplace_review;
    }

    public String getSeller_review() {
        return seller_review;
    }

    public User getUser() {
        return user;
    }

    @SerializedName("item_score")
    Integer itemScore;

    @SerializedName("item_review")
    String itemReview;

    @SerializedName("seller_score")
    Integer sellerScore;

    @SerializedName("seller_review")
    String seller_review;

    @SerializedName("marketplace_score")
    Integer marketplace_score;

    @SerializedName("marketplace_review")
    String marketplace_review;

    @SerializedName("created_at")
    String created_at;

    @SerializedName("user")
    User user;
    //JsonObject user;
}
