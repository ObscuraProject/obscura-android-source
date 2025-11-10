package market.free.tochka.activity;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import java.io.ByteArrayOutputStream;

import market.free.tochka.config.ConfigKeys;
import market.free.tochka.R;
import market.free.tochka.helpers.ImageClassCur;
import market.free.tochka.models.Item;
import market.free.tochka.stores.ItemImageSyncStore;

import static market.free.tochka.tools.BottomMenuHelper.initBottomMenu;
import static market.free.tochka.tools.Images.addRoundedCorners;
import static market.free.tochka.tools.Theming.applyTheme;
import static market.free.tochka.tools.UIHelper.setupNonScreenShot;

/**
 * Activity store item edit data.
 */
public class ActivityStoreItemEdit extends AppCompatActivity {

    private static final int CATEGORY_REQUEST = 1000;
    private static final int CAMERA_REQUEST = 1888;
    private static final int MY_CAMERA_PERMISSION_CODE = 100;
    private static final int RC_PHOTO_PICKER = 1001;

    TextView title, description;
    TextView category;
    Button save, packages, delete;
    String categoryText;
    Integer categoryId;
    Context cnt;
    String type, uuid;
    ImageView photo;
    Bitmap photoBitmap;
    RelativeLayout linlaHeaderProgress;
    LinearLayout mainContent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setupNonScreenShot(this);

        setContentView(R.layout.activity_store_item_edit);

        try {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        } catch (Exception e) {
            e.printStackTrace();
        }

        ActivityStart.workData.setCurrentActivity(this.getClass().toString());

        cnt = getApplicationContext();

        type = getIntent().getExtras().getString("type");

        photo = findViewById(R.id.store_item_photo);
        category = findViewById(R.id.store_item_category);
        packages = findViewById(R.id.store_item_packages);
        save = findViewById(R.id.store_item_save);
        title = findViewById(R.id.store_item_title);
        description = findViewById(R.id.store_item_description);
        delete = findViewById(R.id.store_item_delete);

        linlaHeaderProgress = findViewById(R.id.linlaHeaderProgress);
        mainContent = findViewById(R.id.mainContent);

        category.setOnClickListener(v -> startActivityForResult(new Intent(cnt, ActivityItemCategory.class), CATEGORY_REQUEST));

        photo.setOnClickListener(v -> {
//                if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED)
//                {
//                    requestPermissions(new String[]{Manifest.permission.CAMERA}, MY_CAMERA_PERMISSION_CODE);
//                }
//                else
//                {
//                    Intent cameraIntent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
//                    startActivityForResult(cameraIntent, CAMERA_REQUEST);
//                }
            if (checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, MY_CAMERA_PERMISSION_CODE);
            } else {
                Intent photoPickerIntent = new Intent(Intent.ACTION_GET_CONTENT);
                photoPickerIntent.setType("image/*");
                photoPickerIntent.putExtra(Intent.EXTRA_LOCAL_ONLY, false);
                startActivityForResult(Intent.createChooser(photoPickerIntent, "Complete Action Using"), RC_PHOTO_PICKER);
            }

        });

        save.setOnClickListener(v -> {
            mainContent.setVisibility(View.GONE);
            linlaHeaderProgress.setVisibility(View.VISIBLE);

            new RequestSaveInfo().execute();
        });

        switch (type) {
            case "new":
                mainContent.setVisibility(View.VISIBLE);
                linlaHeaderProgress.setVisibility(View.GONE);
                uuid = "";
                packages.setVisibility(View.GONE);
                delete.setVisibility(View.GONE);
                setTitle("Add Item Store");
                break;
            case "edit":
                uuid = getIntent().getExtras().getString("uuid");

                new RequestItemInfo().execute();
                break;
        }

        packages.setOnClickListener(v -> {
            Intent intentApp = new Intent(cnt, ActivityItemPackages.class);
            Bundle bundle = new Bundle();
            bundle.putString("uuid", uuid);
            intentApp.putExtras(bundle);
            startActivity(intentApp);
        });

        delete.setOnClickListener(v -> {
            try {
                if (ActivityStart.APIClient.deleteItem(uuid)) {
                    Intent intent = new Intent(cnt, ActivityStore.class);
                    Bundle bundle = new Bundle();
                    bundle.putString("store_name", ActivityStart.workData.getLogin());
                    intent.putExtras(bundle);
                    startActivity(intent);
                    finish();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        initBottomMenu(this, "");

        overridePendingTransition(R.anim.fadeout, R.anim.fadein);

        applyTheme(this, null, cnt);
    }

    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == CAMERA_REQUEST && resultCode == Activity.RESULT_OK) {
            photoBitmap = (Bitmap) data.getExtras().get("data");
            this.photo.setImageBitmap(photoBitmap);
        }
        if (requestCode == CATEGORY_REQUEST) {
            if (resultCode == RESULT_OK) {
                try {
                    categoryId = data.getExtras().getInt(ConfigKeys.filterCategoryId);
                    categoryText = data.getExtras().getString(ConfigKeys.filterCategory).replace("+", "");
                    TextView tc = findViewById(R.id.store_item_category);
                    category.setText(categoryText);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        if (requestCode == RC_PHOTO_PICKER && resultCode == RESULT_OK && data != null) {
            Uri pickedImage = data.getData();
            try {
                photoBitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), pickedImage);
                this.photo.setImageBitmap(photoBitmap);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Request write, read permission for sdcard.
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == MY_CAMERA_PERMISSION_CODE) {
            if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Intent photoPickerIntent = new Intent(Intent.ACTION_GET_CONTENT);
                photoPickerIntent.setType("image/*");
                photoPickerIntent.putExtra(Intent.EXTRA_LOCAL_ONLY, false);
                startActivityForResult(Intent.createChooser(photoPickerIntent, "Complete Action Using"), RC_PHOTO_PICKER);
//                Toast.makeText(this, "camera permission granted", Toast.LENGTH_LONG).show();
//                Intent cameraIntent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
//                startActivityForResult(cameraIntent, CAMERA_REQUEST);
            } else {
                Toast.makeText(this, "camera permission denied", Toast.LENGTH_LONG).show();
            }
        }


    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                onBackPressed();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    @Override
    public void onBackPressed() {
        finish();
    }

    /**
     * Request save info.
     */
    class RequestSaveInfo extends AsyncTask<Void, Void, Boolean> {
        @Override
        protected Boolean doInBackground(Void... voids) {
            try {
                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                photoBitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
                return ActivityStart.APIClient.saveItem(uuid, categoryId, title.getText().toString(), description.getText().toString(), stream.toByteArray()) != null;
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }

        }

        @Override
        protected void onPostExecute(Boolean items) {
            if (items) {
                Intent intent = new Intent(cnt, ActivityStore.class);
                Bundle bundle = new Bundle();
                bundle.putString("store_name", ActivityStart.workData.getLogin());
                intent.putExtras(bundle);
                startActivity(intent);
                finish();
            } else {
                mainContent.setVisibility(View.VISIBLE);
                linlaHeaderProgress.setVisibility(View.GONE);
            }
        }
    }

    /**
     * The type Request item info.
     */
    class RequestItemInfo extends AsyncTask<Void, Void, Item> {
        @Override
        protected Item doInBackground(Void... voids) {
            try {
                return ActivityStart.APIClient.item(ActivityStart.workData.getLogin(), uuid);
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        @Override
        protected void onPostExecute(Item items) {
            if (items != null) {
                title.setText(items.getName());
                description.setText(items.getDescription());

                ImageClassCur avd = new ImageClassCur();
                avd.curImgView = photo;
                avd.curName = items.getItemImagePath();
//                if(ActivityStart.workData.getSerpAvatars(avd.curName)!=null) {
//                    photo.setImageBitmap(addRoundedCorners(ActivityStart.workData.getSerpAvatars(avd.curName),5));
//                }else{
                new RequestImageProductAsync().execute(avd);
//                }
                mainContent.setVisibility(View.VISIBLE);
                linlaHeaderProgress.setVisibility(View.GONE);
            } else {
                //Exception e = new NullPointerException();
                //showError(e);
            }
        }
    }

    /**
     * Request product image from server async.
     */
    private class RequestImageProductAsync extends AsyncTask<ImageClassCur, Void, ImageClassCur> {

        @Override
        protected ImageClassCur doInBackground(ImageClassCur... params) {
            String path = params[0].curName;
            params[0].curBitmap = ItemImageSyncStore.getInstance().getImageItem(path);
            return params[0];
        }

        @Override
        protected void onPostExecute(final ImageClassCur result) {
            try {
                result.curImgView.setImageBitmap(addRoundedCorners(result.curBitmap, 5));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        @Override
        protected void onPreExecute() {
        }

        @Override
        protected void onProgressUpdate(Void... values) {
        }
    }
}
