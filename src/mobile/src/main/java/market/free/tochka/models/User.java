package market.free.tochka.models;

import com.google.gson.annotations.SerializedName;

public class User {

    @SerializedName("username")
    String username;

    @SerializedName("registration_date")
    String registration_date;

    @SerializedName("last_login_date")
    String last_login_date;

    @SerializedName("bitmessage")
    String bitmessage;

    @SerializedName("tox")
    String tox;

    @SerializedName("email")
    String email;

    @SerializedName("pgp")
    String pgp;

    @SerializedName("description")
    String description;

    @SerializedName("long_description")
    String long_description;

    @SerializedName("is_admin")
    boolean is_admin;

    @SerializedName("is_staff")
    boolean is_staff;

    @SerializedName("is_store")
    boolean is_store;

    @SerializedName("vendor_level")
    Integer vendor_level;

    @SerializedName("buyer_level")
    Integer buyer_level;

    public String getRegistrationDate() {
        return registration_date;
    }

    public String getPgp() {
        return pgp;
    }

    public String getLongDescription() {
        return long_description;
    }

    public String getLastLoginDate() {
        return last_login_date;
    }

    public String getDescription() {
        return description;
    }

    public Integer getBuyerLevel() {
        return buyer_level;
    }

    public Integer getVendorLevel() {
        return vendor_level;
    }

    public String getBitmessage() {
        return bitmessage;
    }

    public String getEmail() {
        return email;
    }

    public String getTox() {
        return tox;
    }

    public String getUsername() {
        return username;
    }

    public boolean isAdmin() { return is_admin; }

    public boolean isStaff() {
        return is_staff;
    }


    public boolean isStore() {
        return is_store;
    }

}
