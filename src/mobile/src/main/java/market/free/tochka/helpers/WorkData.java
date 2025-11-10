package market.free.tochka.helpers;

import android.content.Context;
import android.graphics.Bitmap;

import market.free.tochka.config.ConfigKeys;
import market.free.tochka.models.Notification;

import static market.free.tochka.tools.Debug.log;
import static market.free.tochka.tools.FileSystem.readBitmapConfig;
import static market.free.tochka.tools.FileSystem.readIntConfig;
import static market.free.tochka.tools.FileSystem.readStringConfig;
import static market.free.tochka.tools.FileSystem.writeBitmapConfig;
import static market.free.tochka.tools.FileSystem.writeIntConfig;
import static market.free.tochka.tools.FileSystem.writeStringConfig;

/**
 * Work data (helper class). Working with cached data in memory.
 */
public class WorkData {

    /**
     * Instantiates a new Work data.
     *
     * @param context the context
     */
    public WorkData(Context context){
        this.context = context;

        this.login = readStringConfig(context,"curuser");
        this.avatar = readBitmapConfig(context,"ava");

        this.isAdmin = readIntConfig(context,ConfigKeys.user_is_admin) == 1;
        this.isVendor = readIntConfig(context,ConfigKeys.user_is_vendor) == 1;
        this.isGuest = readIntConfig(context,ConfigKeys.user_is_guest) == 1;
        this.isBuyer = readIntConfig(context,ConfigKeys.user_is_buyer) == 1;
    }

    /**
     * Sets avatar.
     *
     * @param avatar the avatar
     */
    public void setAvatar(Bitmap avatar) {
        this.avatar = avatar;
        writeBitmapConfig(context,"ava",avatar);
    }

    /**
     * Gets avatar.
     *
     * @return the avatar
     */
    public Bitmap getAvatar() {
        return avatar;
    }

    /**
     * Gets login.
     *
     * @return the login
     */
    public String getLogin() {
        return this.login;
    }

    /**
     * Sets login.
     *
     * @param login the login
     */
    public void setLogin(String login) {
        this.login = login;
        writeStringConfig(context,"curuser",login);
    }

    /**
     * Gets current activity.
     *
     * @return the current activity
     */
    public String getCurrentActivity() {
        return currentActivity;
    }

    /**
     * Sets current activity.
     *
     * @param currentActivity the current activity
     */
    public void setCurrentActivity(String currentActivity) {
        this.currentActivity = currentActivity;
        log(currentActivity);
    }

    /**
     * Sets admin.
     *
     * @param admin the admin
     */
    public void setAdmin(Boolean admin) {
        isAdmin = admin;
        writeIntConfig(context, ConfigKeys.user_is_admin,1);
    }

    /**
     * Sets buyer.
     *
     * @param buyer the buyer
     */
    public void setBuyer(Boolean buyer) {
        isBuyer = buyer;
        if(isBuyer) {
            writeIntConfig(context, ConfigKeys.user_is_buyer, 1);
        }else{
            writeIntConfig(context, ConfigKeys.user_is_buyer, 0);
        }
    }

    /**
     * Sets guest.
     *
     * @param guest the guest
     */
    public void setGuest(Boolean guest) {
        isGuest = guest;
        writeIntConfig(context, ConfigKeys.user_is_guest,1);
    }

    /**
     * Sets vendor.
     *
     * @param vendor the vendor
     */
    public void setVendor(Boolean vendor) {
        isVendor = vendor;
        if(isVendor) {
            writeIntConfig(context, ConfigKeys.user_is_vendor, 1);
        }else{
            writeIntConfig(context, ConfigKeys.user_is_vendor, 0);
        }
    }

    /**
     * Sets staff.
     *
     * @param staff the staff
     */
    public void setStaff(Boolean staff) {
        isStaff = staff;
    }

    /**
     * Gets admin.
     *
     * @return the admin
     */
    public Boolean getAdmin() {
        return isAdmin;
    }

    /**
     * Gets buyer.
     *
     * @return the buyer
     */
    public Boolean getBuyer() {
        return isBuyer;
    }

    /**
     * Gets guest.
     *
     * @return the guest
     */
    public Boolean getGuest() {
        return isGuest;
    }

    /**
     * Gets vendor.
     *
     * @return the vendor
     */
    public Boolean getVendor() {
        log("vendor status :" +isVendor);
        return isVendor;
    }

    /**
     * Gets staff.
     *
     * @return the staff
     */
    public Boolean getStaff() {
        return isStaff;
    }

    /**
     * Sets shop need verification.
     *
     * @param shopNeedVerification the shop need verification
     */
    public void setShopNeedVerification(Boolean shopNeedVerification) {
        isShopNeedVerification = shopNeedVerification;
    }

    /**
     * Gets shop need verification.
     *
     * @return the shop need verification
     */
    public Boolean getShopNeedVerification() {
        if(isShopNeedVerification!=null) {
            return isShopNeedVerification;
        }else{
            return false;
        }
    }

    /**
     * The Context.
     */
    Context context;
    /**
     * The Login.
     */
    String login;
    /**
     * The Avatar.
     */
    Bitmap avatar;

    /**
     * The Current activity.
     */
    String currentActivity = "";

    /**
     * The Is admin.
     */
    Boolean isAdmin;
    /**
     * The Is vendor.
     */
    Boolean isVendor;
    /**
     * The Is buyer.
     */
    Boolean isBuyer;
    /**
     * The Is guest.
     */
    Boolean isGuest;
    /**
     * The Is staff.
     */
    Boolean isStaff;
    /**
     * The Is shop need verification.
     */
    Boolean isShopNeedVerification;

    /**
     * The Notification short.
     */
    public Notification notification;



}
