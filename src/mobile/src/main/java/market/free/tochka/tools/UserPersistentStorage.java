package market.free.tochka.tools;

import android.content.Context;
import android.graphics.Bitmap;

import market.free.tochka.activity.ActivityStart;
import market.free.tochka.models.Store;
import market.free.tochka.models.User;
import market.free.tochka.models.WalletsSummary;
import market.free.tochka.stores.UserAvatarSyncStore;

import static market.free.tochka.tools.FileSystem.readStringConfig;
import static market.free.tochka.tools.FileSystem.writeStringConfig;

public class UserPersistentStorage {
    /**
     * As have auth boolean.
     *
     * @param cnt the cnt
     * @return the boolean
     */
    public static boolean userIsAuthenticated(Context cnt){
        return getToken(cnt).length() > 0;
    }

    /**
     * Get token string.
     *
     * @param cnt the cnt
     * @return the string
     */
    public static String getToken(Context cnt){
        return readStringConfig(cnt,"token");
    }

    /**
     * Get final balance string.
     *
     * @param cnt the cnt
     * @return the string
     */
    public static String getFinalBalance(Context cnt){
        Double resutl = 0.0;//error with empty string
        try {
            resutl += Double.parseDouble(readStringConfig(cnt, "btc_balance_usd"));
            resutl += Double.parseDouble(readStringConfig(cnt, "eth_balance_usd"));
            //resutl += Double.parseDouble(Tools.readStringConfig(cnt, "btc_balance_bch"));
        }catch (Exception ignored){

        }
        if( resutl == 0.0) return "0";
        return resutl.toString();
    }

    /**
     * APIMobileAppResponse wallet info.
     *
     * @param context the context
     * @return the boolean
     */
    public static boolean updateWalletInfo(Context context){
        WalletsSummary data = null;
        try {
            data = ActivityStart.APIClient.wallets();
        }catch (Exception e){
            e.printStackTrace();
            return false;
        }
        try{
            writeStringConfig(context,"w_captcha",data.getCaptchaId());

            writeStringConfig(context,"btc_balance",data.getBtcBalance().getBalance().toString());
            writeStringConfig(context,"eth_balance",data.getEthBalance().getBalance().toString());
            //Tools.writeStringConfig(context,"bch_balance",data.getBch_balance().getBalance().toString());

            writeStringConfig(context,"btc_wallet",data.getBtcWallet().getPublic_key());
            writeStringConfig(context,"eth_wallet",data.getEthWallet().getPublicKey());
            //Tools.writeStringConfig(context,"bch_wallet",data.getBch_wallet().getPublicKey());

            Double btc_usd = data.getCurrencyRates().getUSD().getBTC() * data.getBtcBalance().getBalance();
            writeStringConfig(context,"btc_balance_usd", btc_usd.toString());
            Double btc_eth = data.getCurrencyRates().getUSD().getETH() * data.getEthBalance().getBalance();
            writeStringConfig(context,"eth_balance_usd", btc_eth.toString());
            //Double btc_bch = data.getCurrencyRates().getUSD().getBCH() * data.getBch_balance().getBalance();
            //Tools.writeStringConfig(context,"btc_balance_bch", btc_bch.toString());

            return true;
        }catch (Exception e){
            e.printStackTrace();
            return false;
        }
    }

    /**
     * APIMobileAppResponse user info after auth.
     *
     * @param cnt the cnt
     * @return the boolean
     */
    public static boolean updateUserInfoAfterAuth(Context cnt){
        try {
            if(ActivityStart.workData.getAvatar()==null) {
                User usr = ActivityStart.APIClient.userByToken();
                if (usr != null) {
                    ActivityStart.workData.setLogin(usr.getUsername());
                    Bitmap ca = UserAvatarSyncStore.getInstance().getImageUserAvatar(usr.getUsername());
                    ActivityStart.workData.setAvatar(ca);
                    updateWalletInfo(cnt);

                    ActivityStart.workData.setAdmin(usr.isAdmin());
                    ActivityStart.workData.setVendor(usr.isStore());
                    ActivityStart.workData.setStaff(usr.isStaff());
                    ActivityStart.workData.setBuyer(!usr.isStore());

                    writeStringConfig(cnt,"profile_description",usr.getDescription());
                    writeStringConfig(cnt,"profile_long_description",usr.getLongDescription());
                }else{
                    writeStringConfig(cnt,"token","");
                    return false;
                }
                return true;
            }else {
                if (ActivityStart.workData.getVendor()) {
                    Store store = ActivityStart.APIClient.store(ActivityStart.workData.getLogin()).getStore();
                    if (store.isVerification_required()) {
                        ActivityStart.workData.setShopNeedVerification(true);
                    }
                }
                return true;
            }
        }catch (Exception e){
            writeStringConfig(cnt,"token","");
            e.printStackTrace();
            return false;
        }
    }
}
