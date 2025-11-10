package market.free.tochka.models;

import androidx.databinding.BaseObservable;

import com.google.gson.JsonArray;
import com.google.gson.annotations.SerializedName;

public class SERPItems extends BaseObservable {
    public String getStorename() {
        return storename;
    }

    public void setStorename(String storename) {
        this.storename = storename;
    }

    public String getStoreScore() {
        return storeScore;
    }

    public void setStoreScore(String storeScore) {
        this.storeScore = storeScore;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getItemDescription() {
        return itemDescription;
    }

    public void setItemDescription(String itemDescription) {
        this.itemDescription = itemDescription;
    }

    public String getItemScore() {
        return itemScore;
    }

    public void setItemScore(String itemScore) {
        this.itemScore = itemScore;
    }

    public JsonArray getPriceRange() {
        return itemPriceRange;
    }

    public String getPriceMin(){
        try{
            return this.itemPriceRange.get(0).getAsString();
        }catch (Exception e){
            return "";
        }
    }

    public String getPriceMax(){
        try{
            return this.itemPriceRange.get(1).getAsString();
        }catch (Exception e){
            return "";
        }
    }

    public void setPriceRange(JsonArray itemPriceRange) {
        this.itemPriceRange = itemPriceRange;
    }

    public String getCountryShippingFrom() {
        return itemCountryShippingFrom;
    }

    public void setCountryShippingFrom(String itemCountryShippingFrom) {
        this.itemCountryShippingFrom = itemCountryShippingFrom;
    }

    public String getCountryShippingTo() {
        return itemCountryShippingTo;
    }

    public void setCountryShippingTo(String itemCountryShippingTo) {
        this.itemCountryShippingTo = itemCountryShippingTo;
    }

    public String getItemUuid() {
        return itemUuid;
    }

    public void setItemUuid(String itemUuid) {
        this.itemUuid = itemUuid;
    }

    public Integer getItemCategoryId(){
        return itemCategoryId;
    }

    public String getItemImagePath(){
        return "/item-image/"+this.itemUuid+"?size=300x300";
    }

    public String getItemIdHash(){
        return getStorename() + ":::" + getItemUuid();
    }


    public String getPriceRance(){
        return getPriceMin()+"-"+getPriceMax()+"$";
    }

    public Float getItemScoreFloat(){
        return Float.parseFloat(getItemScore());
    }

    @SerializedName("storename")
    String storename;
    @SerializedName("store_score")
    String storeScore;
    @SerializedName("item_name")
    String itemName;
    @SerializedName("item_description")
    String itemDescription;
    @SerializedName("item_score")
    String itemScore;
    @SerializedName("price_range")
    JsonArray itemPriceRange;
    @SerializedName("country_shipping_from")
    String itemCountryShippingFrom;
    @SerializedName("country_shipping_to")
    String itemCountryShippingTo;
    @SerializedName("item_uuid")
    String itemUuid;
    @SerializedName("item_category_id")
    Integer itemCategoryId;
}
