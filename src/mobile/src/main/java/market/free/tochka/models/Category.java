package market.free.tochka.models;

import com.google.gson.annotations.SerializedName;

public class Category {

    public Integer getId() {
        return id;
    }

    public Integer getParentId() {
        return parentId;
    }

    public String getNameEn() {
        return nameEn;
    }

    public Category[] getSubcategories() {
        return subcategories;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setNameEn(String nameEn) {
        this.nameEn = nameEn;
    }

    public void setParentId(Integer parentId) {
        this.parentId = parentId;
    }

    public void setSubcategories(Category[] subcategories) {
        this.subcategories = subcategories;
    }

    public Category(Integer id, Integer parentId ,String nameEn, Category[] subcategories){
        this.id = id;
        this.parentId = parentId;
        this.nameEn = nameEn;
        this.subcategories = subcategories;
    }

    @SerializedName("id")
    Integer id;

    @SerializedName("parent_id")
    Integer parentId;

    @SerializedName("name_en")
    String nameEn;

    @SerializedName("subcategories")
    Category[] subcategories;
}
