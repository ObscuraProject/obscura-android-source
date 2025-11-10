package market.free.tochka.models;

import android.graphics.Bitmap;

import androidx.annotation.Nullable;

import com.google.gson.JsonObject;
import com.google.gson.annotations.SerializedName;

public class Item {

    public String getUuid() {
        return uuid;
    }

    public String getDescription() {
        return description;
    }

    public JsonObject getItem_category() {
        return item_category;
    }

    public ItemPackage[] getPackages() {
        return packages;
    }

    public RatingReview[] getRating_reviews() {
        return rating_reviews;
    }

    public Integer getCategory_id() {
        return category_id;
    }

    public String getDescription_html() {
        return description_html;
    }

    public String getName() {
        return name;
    }

    public Integer getNumber_of_sales() {
        return number_of_sales;
    }

    public Integer getNumber_of_views() {
        return number_of_views;
    }

    public String getScore() {
        return score;
    }

    public String getShort_description_html() {
        return short_description_html;
    }

    public String getItemImagePath(){
        return "/item-image/"+this.uuid+"?size=300x300";
    }

    public String getStorename() {
        return storename;
    }

    public void setStorename(String storename){
        this.storename = storename;
    }

    ////////////////////

    public String getItemUuid() {
        return uuid;
    }

    public String getPriceMin(){
        try{
            return packages[0].price_usd;//new JSONArray(packages.toString()).getJSONObject(0).getString("price_usd");
            //return this.itemPriceRange.get(0).getAsString();
        }catch (Exception e){
            return "";
        }
    }

    public String getPriceMax(){
        try{
            return packages[packages.length-1].price_usd;
        }catch (Exception e){
            return "";
        }
    }

    public String getItemIdHash(){ // TODO add store as parametr
        return ":::" + getItemUuid();
    }

    Bitmap curItemImage;

    public void setCurImageBitmap(Bitmap cb){
        this.curItemImage = cb;
    }

    public Bitmap getCurItemImage(){
        return this.curItemImage;
    }

    public String getPriceRance(){
        return getPriceMin()+"-"+getPriceMax()+"$";
    }

    public String getStoreScore() {
        return storeScore;
    }

    public Float getStoreScoreFloat(){ return Float.parseFloat(score);}

    @SerializedName("uuid")
    String uuid;

    @SerializedName("name")
    String name;

    @SerializedName("description")
    String description;

    @SerializedName("category_id")
    Integer category_id;

    @SerializedName("number_of_sales")
    Integer number_of_sales;

    @SerializedName("number_of_views")
    Integer number_of_views;

    @SerializedName("description_html")
    String description_html;

    @SerializedName("short_description_html")
    String short_description_html;

    @Nullable
    @SerializedName("packages")
    ItemPackage[] packages;

    @SerializedName("rating_reviews")
    RatingReview[] rating_reviews;

    @SerializedName("item_category")
    JsonObject item_category;

    @SerializedName("score")
    String score;

    @SerializedName("storename")
    String storename;

    @SerializedName("store_score")
    String storeScore;
}
