package market.free.tochka.api;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;

import androidx.arch.core.util.Function;

import com.google.gson.Gson;

import org.json.JSONObject;

import java.io.IOException;
import java.util.HashMap;

import market.free.tochka.activity.ActivityStart;
import market.free.tochka.tools.StrongVolleyQueueBuilder;
import market.free.tochka.helpers.BitmapCaptcha;
import market.free.tochka.models.APIAuthenticationResponse;
import market.free.tochka.models.Captcha;
import market.free.tochka.models.Category;
import market.free.tochka.models.Country;
import market.free.tochka.models.MessagesThread;
import market.free.tochka.models.Notification;
import market.free.tochka.models.PrivateMessage;
import market.free.tochka.models.Item;
import market.free.tochka.models.APIRegistrationResponse;
import market.free.tochka.models.SERPResponse;
import market.free.tochka.models.SERPItems;
import market.free.tochka.models.Store;
import market.free.tochka.models.StoreResponse;
import market.free.tochka.models.StoreListResponse;
import market.free.tochka.models.Tickets;
import market.free.tochka.models.Transaction;
import market.free.tochka.models.APIMobileAppResponse;
import market.free.tochka.models.TransactionQuery;
import market.free.tochka.models.User;
import market.free.tochka.models.WalletsSummary;

import static market.free.tochka.config.Config.API_DOMAIN;

/**
 * Tochka API client
 * Implements REST API described in http://tochka3evlj3sxdv.onion/help/09_REST_API
 * To access a hidden service from Android we have used OnionKit from Guardian Project
 * https://guardianproject.info/archive/onionkit/
 */
public class TochkaAPIClient extends RESTAPIClient {

    private String API_URL;
    private Gson gson;
    private String token;

    /**
     * Creates Tochka API Client
     *
     * @param apiBase                 API base string -- hostname
     * @param onConnectionEstablished callback when connection is made
     * @param onConnectionException   error callback
     * @throws Exception
     */
    public TochkaAPIClient(
            String apiBase,
            Context context,
            Function<Void, Void> onConnectionEstablished,
            Function<Exception, Void> onConnectionException
    ) throws Exception {
        // API Base
        this.API_URL = apiBase;

        // Callbacks
        this.onConnectionEstablished = onConnectionEstablished;
        this.onConnectionException = onConnectionException;

        // JSON Parser
        this.gson = new Gson();

        // Volley
        StrongVolleyQueueBuilder.
            forMaxSecurity(context).
            withWeakCiphers().
            withSocksProxy().
            withTorValidation().
            build(this);
    }

    /*
        API Methods
    */

    /**
     * Request Search Engine Result Page (SERP) for specified parameters
     *
     * @param page         page
     * @param sortOrder    sorting order
     * @param shippingFrom shipping from
     * @param shippingTo   shipping to
     * @param category     item category
     * @param isDomestic   domestic flag
     * @return SERPResponse class
     * @throws Exception the exception
     */
    public SERPResponse serp(int page,
                             String sortOrder,
                             String shippingFrom,
                             String shippingTo,
                             Integer category,
                             Boolean isDomestic
    ) throws Exception {
        SERPResponse serpResponse = new SERPResponse();

        // Build URI
        String url = Uri.parse(API_URL).buildUpon()
                .appendPath("serp")
                .appendQueryParameter("token", token)
                .appendQueryParameter("page", Integer.toString(page))
                .appendQueryParameter("sortby", sortOrder)
                .appendQueryParameter("category", category.toString())
                .appendQueryParameter("shipping-from", shippingFrom)
                .appendQueryParameter("shipping-to", shippingTo)
                .appendQueryParameter("domestic", (isDomestic ? "1" : "0"))
                .build().toString();

        // Make Request
        String body = performGETRequest(url);

        // Parsing
        JSONObject object = new JSONObject(body);

        serpResponse.page = page;
        serpResponse.pages = object.getInt("number_of_pages");
        serpResponse.items = gson.fromJson(object.get("serp_items").toString(), SERPItems[].class);
        serpResponse.item_categories = gson.fromJson(object.get("item_categories").toString(), Category[].class);

        return serpResponse;
    }

    /**
     * Request Search Engine Result Page (DEALS)
     *
     * @return SERPResponse class
     * @throws Exception the exception
     */
    public SERPResponse deals() throws Exception {
        SERPResponse serpResponse = new SERPResponse();

        // Build URI
        String url = Uri.parse(API_URL).buildUpon()
                .appendPath("deals")
                .appendQueryParameter("token", token)
                .build().toString();

        // Make Request
        String body = performGETRequest(url);

        // Parsing
        JSONObject object = new JSONObject(body);

        serpResponse.page = object.getInt("page");
        serpResponse.pages = object.getInt("number_of_pages");
        serpResponse.items = gson.fromJson(object.get("serp_items").toString(), SERPItems[].class);

        return serpResponse;
    }

    /**
     * Request stores
     *
     * @param page page of list stores
     * @return StoreListResponse class
     * @throws Exception the exception
     */
    public StoreListResponse stores(Integer page) throws Exception {
        StoreListResponse storeListResponse = new StoreListResponse();

        // Build URI
        String url = Uri.parse(API_URL).buildUpon()
                .appendPath("stores")
                .appendQueryParameter("page", page.toString())
                .appendQueryParameter("token", token)
                .build().toString();

        // Make Request
        String body = performGETRequest(url);

        // Parsing
        JSONObject object = new JSONObject(body);

        storeListResponse.items = gson.fromJson(object.get("serp_stores").toString(), Store[].class);
        storeListResponse.page = object.getInt("page");
        storeListResponse.pages = object.getInt("number_of_pages");

        return storeListResponse;
    }

    /**
     * Request countries for form search.
     *
     * @return Country[] class
     * @throws Exception the exception
     */
    public Country[] countries() throws Exception {
        // Build URI
        String url = Uri.parse(API_URL).buildUpon()
                .appendPath("countries")
                .appendQueryParameter("token", token)
                .build().toString();

        // Make Request
        String body = performGETRequest(url);

        // Parsing
        JSONObject object = new JSONObject(body);

        return gson.fromJson(object.get("countries").toString(), Country[].class);
    }

    /**
     * Request all user transactions
     *
     * @return Transaction[] class
     * @throws Exception the exception
     */
    public Transaction[] listTransactions() throws Exception {
        // Build URI
        String url = Uri.parse(API_URL).buildUpon()
                .appendPath("transactions")
                .appendQueryParameter("token", token)
                .build().toString();

        // Make Request
        String body = performGETRequest(url);

        // Parsing
        JSONObject object = new JSONObject(body);

        // Parsing
        return gson.fromJson(object.get("transaction_statuses").toString(), Transaction[].class);
    }

    /**
     * Request user transactions by uuid
     *
     * @param UUID current uuid transaction
     * @return Transaction class
     * @throws Exception the exception
     */
    public TransactionQuery getTransaction(String UUID) throws Exception {
        // Build URI
        String url = Uri.parse(API_URL).buildUpon()
                .appendPath("transactions")
                .appendPath(UUID)
                .appendQueryParameter("token", token)
                .build().toString();

        // Make Request
        String body = performGETRequest(url);

        // Parsing
        JSONObject object = new JSONObject(body);
        return gson.fromJson(object.toString(), TransactionQuery.class);
    }

    /**
     * Request information about store
     *
     * @param storeName current name store
     * @return Store class
     * @throws Exception the exception
     */
    public StoreResponse store(String storeName) throws Exception {
        // Build URI
        String url = Uri.parse(API_URL).buildUpon()
                .appendPath("store")
                .appendPath(storeName)
                .appendQueryParameter("token", token)
                .build().toString();

        // Make Request
        String body = performGETRequest(url);

        // Parsing
        JSONObject object = new JSONObject(body);
        return gson.fromJson(object.toString(), StoreResponse.class);
    }

    /**
     * Request current user profile information
     *
     * @return User class
     * @throws Exception the exception
     */
    public User userByToken() throws Exception {
        // Build URI
        String url = Uri.parse(API_URL).buildUpon()
                .appendPath("auth")
                .appendPath("user")
                .appendQueryParameter("token", token)
                .build().toString();

        // Make Request
        String body = performGETRequest(url);

        // Parsing
        JSONObject object = new JSONObject(body);

        return gson.fromJson(object.get("user").toString(), User.class);
    }

    /**
     * Request categories
     *
     * @return Category class
     * @throws Exception the exception
     */
    public Category[] categories() throws Exception {
        // Build URI
        String url = Uri.parse(API_URL).buildUpon()
                .appendPath("categories")
                .appendQueryParameter("token", token)
                .build().toString();

        // Make Request
        String body = performGETRequest(url);

        // Parsing
        JSONObject object = new JSONObject(body);

        return gson.fromJson(object.get("item_categories").toString(), Category[].class);
    }

    /**
     * Request information about current item
     *
     * @param storeName current name store
     * @param item_uuid current item uuid
     * @return Item class
     * @throws Exception the exception
     */
    public Item item(String storeName, String item_uuid) throws Exception {
        // Build URI
        String url = Uri.parse(API_URL).buildUpon()
                .appendPath("store")
                .appendPath(storeName)
                .appendPath("item")
                .appendPath(item_uuid)
                .appendQueryParameter("token", token)
                .build().toString();

        // Make Request
        String body = performGETRequest(url);

        // Parsing
        JSONObject object = new JSONObject(body);

        return gson.fromJson(object.get("item").toString(), Item.class);
    }

    /**
     * Request for create/save item to store
     *
     * @param uuid item uuid (for create new, use empty)
     * @param category category id to save
     * @param name title item
     * @param description item description
     * @param image item image
     * @return Item class
     * @throws Exception the exception
     */
    public Item saveItem(String uuid,
                         Integer category,
                         String name,
                         String description,
                         byte[] image
    ) throws Exception {
        // Build URI
        String url = Uri.parse(API_URL).buildUpon()
                .appendPath("item")
                .appendPath((uuid.isEmpty() ? "new/edit" : uuid))
                .appendQueryParameter("token", token)
                .build().toString();

        // Build POST params
        HashMap<String, String> params = new HashMap<>();
        params.put("category", category.toString());
        params.put("name", name);
        params.put("description", description);

        RESTAPIClientPOSTParams reqParams = new RESTAPIClientPOSTParams(params);
        reqParams.attachFile("image", "image.png", image);
        // Make Request
        String body = performPOSTRequest(url, reqParams);

        // Parsing
        JSONObject object = new JSONObject(body);

        return gson.fromJson(object.get("item").toString(), Item.class);
    }

    /**
     * Request for delete item from store
     *
     * @param uuid item uuid
     * @throws Exception the exception
     */
    public boolean deleteItem(String uuid) throws Exception {
        // Build URI
        String url = Uri.parse(API_URL).buildUpon()
                .appendPath("item")
                .appendPath( uuid)
                .appendQueryParameter("token", token)
                .build().toString();

        // Build POST params
        RESTAPIClientPOSTParams reqParams = new RESTAPIClientPOSTParams(new HashMap<>());

        // Make Request
        performDELETERequest(url, reqParams);

        return true;
    }


    /**
     * Request for create/edit item package
     *
     * @param uuid              current package uuid (for new use empty)
     * @param itemUuid          current item uuid
     * @param type              type of package
     * @param countryNameEnTo   shipping country to
     * @param countryNameEnFrom shipping country from
     * @param price             price package
     * @param name              package name
     * @param currency          package currency
     * @return the boolean
     * @throws Exception the exception
     */
    public boolean saveItemPackage(
            String uuid,
            String itemUuid, String type,
            String countryNameEnTo,
            String countryNameEnFrom,
            Float price, String name,
            String currency
    ) throws Exception {
        // Build URI
        String url = Uri.parse(API_URL).buildUpon()
                .appendPath("item")
                .appendPath(itemUuid)
                .appendPath("package")
                .appendPath((uuid.isEmpty() ? "new" : uuid))
                .appendQueryParameter("token", token)
                .build().toString();

        // Build POST params
        HashMap<String, String> params = new HashMap<>();
        params.put("type", type);
        params.put("country_name_en_to", countryNameEnTo);
        params.put("country_name_en_from", countryNameEnFrom);
        params.put("price", price.toString());
        params.put("name", name);
        params.put("currency", currency);
        params.put("step", "2");
        params.put("quantity", "0");
        RESTAPIClientPOSTParams reqParams = new RESTAPIClientPOSTParams(params);

        // Make Request
        performPOSTRequest(url, reqParams);

        return true;
    }

    /**
     * Request for delete package from item
     *
     * @param uuid         current item uuid
     * @param package_uuid current package uuid in item
     * @return the boolean
     * @throws Exception the exception
     */
    public boolean deleteItemPackage(String uuid,
                                     String package_uuid
    ) throws Exception {
        // Build URI
        String url = Uri.parse(API_URL).buildUpon()
                .appendPath("item")
                .appendPath(uuid)
                .appendPath("package")
                .appendPath(package_uuid)
                .appendQueryParameter("token", token)
                .build().toString();

        // Build POST params
        HashMap<String, String> params = new HashMap<>();
        RESTAPIClientPOSTParams reqParams = new RESTAPIClientPOSTParams(params);

        // Make Request
        performDELETERequest(url, reqParams);

        return true;
    }

    /**
     * Request all tickets
     *
     * @return tickets[] class
     * @throws Exception the exception
     */
    public Tickets[] listTickets() throws Exception {
        // Build URI
        String url = Uri.parse(API_URL).buildUpon()
                .appendPath("support")
                .appendQueryParameter("token", token)
                .build().toString();

        // Make Request
        String body = performGETRequest(url);

        // Parsing
        JSONObject object = new JSONObject(body);

        return gson.fromJson(object.get("tickets").toString(), Tickets[].class);
    }

    /**
     * Request data about current ticket by uuid.
     *
     * @param uuid current uuid ticket
     * @return tickets class
     * @throws Exception the exception
     */
    public Tickets openTicket(String uuid) throws Exception {
        // Build URI
        String url = Uri.parse(API_URL).buildUpon()
                .appendPath("support")
                .appendPath(uuid)
                .appendQueryParameter("token", token)
                .build().toString();

        // Make Request
        String body = performGETRequest(url);

        // Parsing
        JSONObject object = new JSONObject(body);

        return gson.fromJson(object.get("thread").toString(), Tickets.class);
    }

    /**
     * Request for start new ticket
     *
     * @param title            title ticket
     * @param text             text ticket
     * @param category         category ticket
     * @param captcha_id       captcha id
     * @param captcha          captcha text
     * @param transaction_uuid transaction id (if need add information about this)
     * @return success
     * @throws Exception the exception
     */
    public boolean createTicket(String title,
                                String text,
                                String category,
                                String captcha_id,
                                String captcha,
                                String transaction_uuid
    ) throws Exception {
        // Build URI
        String url = Uri.parse(API_URL).buildUpon()
                .appendPath("support")
                .appendPath("new")
                .appendQueryParameter("token", token)
                .build().toString();

        // Build POST params
        HashMap<String, String> params = new HashMap<>();
        params.put("title", title);
        params.put("text", text);
        params.put("category", category);
        params.put("captcha_id", captcha_id);
        params.put("captcha", captcha);
        if (transaction_uuid.length() > 0) {
            params.put("transaction_uuid", transaction_uuid);
        }
        RESTAPIClientPOSTParams reqParams = new RESTAPIClientPOSTParams(params);

        // Make Request
        performPOSTRequest(url, reqParams);

        // Parsing
        //JSONObject object = new JSONObject(body);

        return true;
    }

    /**
     * Request for send message in current ticket by uuid
     *
     * @param uuid       ticket uuid
     * @param text       message text
     * @param captcha_id captcha id
     * @param captcha    captcha text
     * @return boolean
     * @throws Exception the exception
     */
    public boolean sendTicketMessage(String uuid,
                                     String text,
                                     String captcha_id,
                                     String captcha
    ) throws Exception {
        // Build URI
        String url = Uri.parse(API_URL).buildUpon()
                .appendPath("support")
                .appendPath(uuid)
                .appendQueryParameter("token", token)
                .build().toString();

        // Build POST params
        HashMap<String, String> params = new HashMap<>();
        params.put("text", text);
        params.put("captcha_id", captcha_id);
        params.put("captcha", captcha);
        RESTAPIClientPOSTParams reqParams = new RESTAPIClientPOSTParams(params);

        // Make Request
        performPOSTRequest(url, reqParams);

        // Parsing
        //JSONObject object = new JSONObject(body);

        return true;
    }

    /**
     * Request all private message list for logged user
     *
     * @return MessagesThread[] class
     * @throws Exception the exception
     */
    public MessagesThread[] listPM() throws Exception {
        // Build URI
        String url = Uri.parse(API_URL).buildUpon()
                .appendPath("messages")
                .appendQueryParameter("token", token)
                .build().toString();

        // Make Request
        String body = performGETRequest(url);

        // Parsing
        JSONObject object = new JSONObject(body);

        return gson.fromJson(object.get("threads").toString(), MessagesThread[].class);
    }

    /**
     * Request messages from dialog by username;
     *
     * @param username username
     * @return PrivateMessage[] class
     * @throws Exception the exception
     */
    public PrivateMessage[] listPrivateMessaged(String username) throws Exception {
        // Build URI
        String url = Uri.parse(API_URL).buildUpon()
                .appendPath("messages")
                .appendPath(username)
                .appendQueryParameter("token", token)
                .build().toString();

        // Make Request
        String body = performGETRequest(url);

        // Parsing
        JSONObject object = new JSONObject(body);

        return gson.fromJson(object.getJSONObject("thread").get("messages").toString(), PrivateMessage[].class);
    }

    /**
     * Send private message
     *
     * @param login      username to send
     * @param text       text message
     * @param captcha_id captcha id
     * @param captcha    captcha text
     * @return success
     * @throws Exception exception
     */
    public boolean sendPrivateMessage(String login, String text, String captcha_id, String captcha) throws Exception {
        // Build URI
        String url = Uri.parse(API_URL).buildUpon()
                .appendPath("messages")
                .appendPath(login)
                .appendQueryParameter("token",token)
                .build().toString();

        // Build POST params
        HashMap<String, String> params = new HashMap<>();
        params.put("text", text);
        params.put("captcha_id", captcha_id);
        params.put("captcha", captcha);
        RESTAPIClientPOSTParams reqParams = new RESTAPIClientPOSTParams(params);

        // Make Request
        performPOSTRequest(url, reqParams);

        return true;
    }

    /**
     * Request notifications form server (messages counts, tickets, balances, etc)
     *
     * @return Notification class
     * @throws Exception the exception
     */
    public Notification listNotificationShort() throws Exception {
        // Build URI
        String url = Uri.parse(API_URL).buildUpon()
                .appendPath("notifications")
                .appendQueryParameter("token", token)
                .build().toString();

        // Make Request
        String body = performGETRequest(url);

        // Parsing
        JSONObject object = new JSONObject(body);

        return gson.fromJson(object.get("notifications").toString(), Notification.class);
    }


    /**
     * Authenticate user
     *
     * @param username   username
     * @param passphrase passphrase
     * @param captcha_id captcha id
     * @param captcha    captcha text
     * @return APIAuthenticationResponse class
     * @throws Exception the exception
     */
    public APIAuthenticationResponse login(String username,
                                           String passphrase,
                                           String captcha_id,
                                           String captcha
    ) throws Exception {
        // Build URI
        String url = Uri.parse(API_URL).buildUpon()
                .appendPath("auth")
                .appendPath("login")
                .build().toString();

        // Build POST params
        HashMap<String, String> params = new HashMap<>();
        params.put("username",username);
        params.put("passphrase",passphrase);
        params.put("captcha_id",captcha_id);
        params.put("captcha",captcha);
        RESTAPIClientPOSTParams reqParams = new RESTAPIClientPOSTParams(params);

        // Make Request
        String body = performPOSTRequest(url, reqParams);

        // Parsing
        JSONObject object = new JSONObject(body);

        APIAuthenticationResponse response = gson.fromJson(object.toString(), APIAuthenticationResponse.class);

        if (response.getApiSession() != null) {
            setToken(response.getApiSession().getToken());
        }

        return response;
    }

    /**
     * Authenticate through 2-factor authentication
     *
     * @param username         username
     * @param passphrase       passphrase
     * @param decryptedMessage decrypted message
     * @return string
     * @throws Exception the exception
     */
    public APIAuthenticationResponse login2FA(String username,
                           String passphrase,
                           String decryptedMessage
    ) throws Exception{
        // Build URI
        String url = Uri.parse(API_URL).buildUpon()
                .appendPath("auth")
                .appendPath("login")
                .build().toString();

        // Build POST params
        HashMap<String, String> params = new HashMap<>();
        params.put("username",username);
        params.put("passphrase",passphrase);
        params.put("token",token);
        params.put("decryptedmessage",decryptedMessage);
        RESTAPIClientPOSTParams reqParams = new RESTAPIClientPOSTParams(params);

        // Make Request
        String body = performPOSTRequest(url, reqParams);

        // Parsing
        JSONObject object = new JSONObject(body);
        APIAuthenticationResponse response = gson.fromJson(object.toString(), APIAuthenticationResponse.class);

        return response;
    }

    /**
     * APIRegistrationResponse new user
     *
     * @param username     username
     * @param passphrase_1 passphrase 1
     * @param passphrase_2 passphrase 2 (for confirmation)
     * @param role         role user
     * @param invite_code  invite code
     * @param captcha_id   captcha id
     * @param captcha      captcha text
     * @return success
     * @throws Exception   exception
     */
    public APIRegistrationResponse register(String username,
                                            String passphrase_1,
                                            String passphrase_2,
                                            String role,
                                            String invite_code,
                                            String captcha_id,
                                            String captcha
    ) throws Exception {
        // Build URI
        String url = Uri.parse(API_URL).buildUpon()
                .appendPath("auth")
                .appendPath("register")
                .build().toString();

        // Build POST params
        HashMap<String, String> params = new HashMap<>();
        params.put("username",username);
        params.put("passphrase_1",passphrase_1);
        params.put("passphrase_2",passphrase_2);
        params.put("role",role);
        params.put("invite_code",invite_code);
        params.put("captcha_id",captcha_id);
        params.put("captcha",captcha);
        RESTAPIClientPOSTParams reqParams = new RESTAPIClientPOSTParams(params);

        // Make Request
        String body = performPOSTRequest(url, reqParams);

        // Parsing
        JSONObject object = new JSONObject(body);

        APIRegistrationResponse items = gson.fromJson(object.toString(), APIRegistrationResponse.class);

        if (items.getApiSession() != null) {
            setToken(items.getApiSession().getToken());
        }

        return items;
    }


    /**
     * Request captcha image
     *
     * @param type type captcha
     * @return BitmapCaptcha class
     * @throws Exception the exception
     */
    public BitmapCaptcha getCaptcha(String type) throws Exception {
        BitmapCaptcha bitmapCaptcha = new BitmapCaptcha();
        String json_captcha;
        Captcha captcha = new Captcha();
        if (type.equals("login") || type.equals("register")) {
            // Build URI
            String url = Uri.parse(API_URL).buildUpon()
                    .appendPath("auth")
                    .appendPath(type)
                    .build().toString();

            // Make Request
            json_captcha = ActivityStart.APIClient.performGETRequest(url);
            captcha = gson.fromJson(json_captcha, Captcha.class);
        } else {
            captcha.setCaptchaId(type);
        }

        bitmapCaptcha.captchaId = captcha.getCaptchaId();

        // Build URI
        String url = Uri.parse(API_DOMAIN).buildUpon()
                .appendPath("captcha")
                .appendPath(captcha.getCaptchaId())
                .build().toString();

        // Make Request
        byte[] img = ActivityStart.APIClient.downloadFile(url);

        bitmapCaptcha.captcha = BitmapFactory.decodeByteArray(img, 0, img.length);
        return bitmapCaptcha;
    }
    /**
     * Request item category image
     *
     * @param id     id category
     * @param width  width
     * @param height height
     * @return Bitmap
     */
    public Bitmap getImageCategory(String id, Integer width, Integer height) throws Exception{
        // Build URI
        String url = Uri.parse(API_DOMAIN).buildUpon()
                .appendPath("item-category-image")
                .appendPath(id)
                .appendQueryParameter("size", width + "x" + height)
                .build().toString();

        // Make Request
        byte[] img = ActivityStart.APIClient.downloadFile(url);

        // Parsing
        return BitmapFactory.decodeByteArray(img, 0, img.length);
    }

    /**
     * Request image by url
     *
     * @param url full url without domain
     * @return Bitmap
     */
    public Bitmap getImageFullPath(String url) throws Exception{
        // Make Request
        byte[] img = ActivityStart.APIClient.downloadFile(API_DOMAIN + url);

        // Parsing
        return BitmapFactory.decodeByteArray(img, 0, img.length);
    }

    /**
     * Request user avatar
     *
     * @param nick username
     * @return Bitmap
     */
    public Bitmap getUserAvatar(String nick) throws Exception{
        // Build URI
        String url = Uri.parse(API_DOMAIN).buildUpon()
                .appendPath("user-avatar")
                .appendPath(nick)
                .appendQueryParameter("size","small")
                .build().toString();

        // Make Request
        byte[] img = ActivityStart.APIClient.downloadFile(url);

        // Parsing
        return BitmapFactory.decodeByteArray(img, 0, img.length);
    }

    /**
     * Make purchase
     *
     * @param username    username
     * @param item_uuid   item uuid
     * @param hash        hash
     * @param wallet      wallet
     * @param quantity    quantity
     * @param address     delivery address
     * @param shipping_id shipping id
     * @return success
     */
    public boolean makeReservation(String username,
                                   String item_uuid,
                                   String hash,
                                   String wallet,
                                   String quantity,
                                   String address,
                                   String shipping_id
    ) throws Exception {
        // Build URI
        String url = Uri.parse(API_URL).buildUpon()
                .appendPath("store")
                .appendPath(username)
                .appendPath("item")
                .appendPath(item_uuid)
                .appendPath("package")
                .appendPath(hash)
                .appendPath("book")
                .appendQueryParameter("token", token)
                .build().toString();

        // Build POST params
        HashMap<String, String> params = new HashMap<>();
        params.put("type", wallet);
        params.put("quantity", quantity);
        params.put("shipping_id", shipping_id);
        params.put("shipping_address", address);
        RESTAPIClientPOSTParams reqParams = new RESTAPIClientPOSTParams(params);

        // Make Request
        String json = ActivityStart.APIClient.performPOSTRequest(url, reqParams);

        return json.length() != 0;
    }

    /**
     * Request to send coins
     *
     * @param wallet_type wallet type (BTC / ETH)
     * @param captcha_id  captcha id
     * @param captcha     captcha text
     * @param amount      amount
     * @param address     address to send
     * @return success
     */
    public boolean sendCoins(String wallet_type,
                             String captcha_id,
                             String captcha,
                             String amount,
                             String address
    ) throws Exception{
        // Build URI
        String url = Uri.parse(API_URL).buildUpon()
                .appendPath("wallet")
                .appendPath(wallet_type)
                .appendPath("send")
                .appendQueryParameter("token", token)
                .build().toString();

        // Build POST params
        HashMap<String, String> params = new HashMap<>();
        params.put("captcha_id", captcha_id);
        params.put("captcha", captcha);
        params.put("amount", amount);
        params.put("address", address);
        RESTAPIClientPOSTParams reqParams = new RESTAPIClientPOSTParams(params);

        // Make Request
        String json = ActivityStart.APIClient.performPOSTRequest(url, reqParams);

        return json.length() != 0;
    }


    /**
     * Request to save profile
     *
     * @param name  name filed
     * @param value value
     * @return success
     */
    public boolean saveSettings(String name,
                                String value
    ) throws Exception{
        // Build URI
        String url = Uri.parse(API_URL).buildUpon()
                .appendPath("settings")
                .appendQueryParameter("token", token)
                .build().toString();

        // Build POST params
        HashMap<String, String> params = new HashMap<>();
        params.put(name, value);
        if (name.equals("pass")) {
            params.put("old_password", value.split("|||")[0]);
            params.put("new_password", value.split("|||")[1]);
        }
        RESTAPIClientPOSTParams reqParams = new RESTAPIClientPOSTParams(params);

        // Make Request
        String json = ActivityStart.APIClient.performPOSTRequest(url, reqParams);

        return json.length() != 0;
    }

    /**
     * Save pgp settings. (Step 1: public key; Step 2: decrypted message)
     *
     * @param step  step (1 or 2)
     * @param key   key
     * @param value value
     * @return the string
     */
    public String saveSettingsPGP(Integer step,
                                  String key,
                                  String value
    ) throws Exception{
        // Build URI
        String url = Uri.parse(API_URL).buildUpon()
                .appendPath("settings")
                .appendPath("pgp")
                .appendPath("step" + step)
                .appendQueryParameter("token", token)
                .build().toString();

        // Build POST params
        HashMap<String, String> params = new HashMap<>();
        params.put("pgp_public_key", key);
        if (step == 2) {
            params.put("secret_text", value);
        }
        RESTAPIClientPOSTParams reqParams = new RESTAPIClientPOSTParams(params);

        // Make Request
        String json = ActivityStart.APIClient.performPOSTRequest(url, reqParams);

        // Parsing
        return new JSONObject(json).getString("secret_text");
    }

    /**
     * Send private message for transaction
     *
     * @param uuid uuid transaction
     * @param text \text message
     * @return MessagesThread class
     * @throws Exception the exception
     */
    public MessagesThread sendTransactionChatMessage(String uuid,
                                                      String text
    ) throws Exception {
        // Build URI
        String url = Uri.parse(API_URL).buildUpon()
                .appendPath("transactions")
                .appendPath(uuid)
                .appendQueryParameter("token", token)
                .build().toString();

        // Build POST params
        HashMap<String, String> params = new HashMap<>();
        params.put("text", text);
        RESTAPIClientPOSTParams reqParams = new RESTAPIClientPOSTParams(params);

        // Make Request
        String body = performPOSTRequest(url, reqParams);

        // Parsing
        JSONObject object = new JSONObject(body);

        return gson.fromJson(object.get("thread").toString(), MessagesThread.class);
    }

    /**
     * Request wallets
     *
     * @return WalletsSummary class
     * @throws IOException the io exception
     */
    public WalletsSummary wallets() throws Exception {
        // Build URI
        String url = Uri.parse(API_URL).buildUpon()
                .appendPath("wallet")
                .appendQueryParameter("token", token)
                .build().toString();

        // Make Request
        String body = performGETRequest(url);

        // Parsing
        JSONObject object = new JSONObject(body);

        return gson.fromJson(object.toString(), WalletsSummary.class);
    }

    /**
     * Request latest version application from server.
     *
     * @return last version
     * @throws IOException the io exception
     */
    public APIMobileAppResponse getLastVersion() throws Exception {
        // Build URI
        String url = Uri.parse(API_DOMAIN).buildUpon()
                .appendPath("app-manifest.json")
                .appendQueryParameter("token", token)
                .build().toString();

        // Make Request
        String body = performGETRequest(url);

        // Parsing
        JSONObject object = new JSONObject(body);

        return gson.fromJson(object.toString(), APIMobileAppResponse.class);
    }

    public void setToken(String token) {
        this.token = token;
    }
}