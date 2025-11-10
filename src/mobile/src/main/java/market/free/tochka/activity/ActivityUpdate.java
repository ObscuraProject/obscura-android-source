package market.free.tochka.activity;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.StrictMode;
import android.view.View;
import android.widget.Button;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import java.io.File;

import market.free.tochka.config.Config;
import market.free.tochka.R;
import market.free.tochka.models.APIMobileAppResponse;

import static market.free.tochka.tools.BottomMenuHelper.initBottomMenu;
import static market.free.tochka.tools.FileSystem.getDownloadPath;
import static market.free.tochka.tools.FileSystem.writeByteArraysToFile;
import static market.free.tochka.tools.Theming.applyTheme;
import static market.free.tochka.tools.UIHelper.checkSecuredActivity;
import static market.free.tochka.tools.UIHelper.setupNonScreenShot;


/**
 * Activity for update new version application.
 */
public class ActivityUpdate extends AppCompatActivity {

    final String[] permissions = {Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE};
    Context cnt;
    RelativeLayout loader, updateContent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setupNonScreenShot(this);

        setContentView(R.layout.activity_update);

        StrictMode.VmPolicy.Builder builder = new StrictMode.VmPolicy.Builder();
        StrictMode.setVmPolicy(builder.build());

        cnt = getApplicationContext();

        loader = findViewById(R.id.linlaHeaderProgress);
        updateContent = findViewById(R.id.updateContent);

        initBottomMenu(this, "");

        ActivityCompat.requestPermissions(ActivityUpdate.this, permissions, 1);

        overridePendingTransition(R.anim.fadeout, R.anim.fadein);

        applyTheme(this, null, cnt);
    }

    /**
     * Request permission read, write to sdcard.
     */
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions, int[] grantResults) {
        switch (requestCode) {
            case 1: {
                if (grantResults.length > 0
                        && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    new RequestLastVersionAsync().execute();
                } else {
                    startActivity(getIntent());
                    finishAffinity();
                }
            }

        }
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        checkSecuredActivity(this);
    }

    /**
     * Request latest version from server async(json)
     */
    private class RequestLastVersionAsync extends AsyncTask<Void, Void, APIMobileAppResponse> {

        @Override
        protected APIMobileAppResponse doInBackground(Void... params) {
            try {
                return ActivityStart.APIClient.getLastVersion();
            } catch (Exception e) {
                return null;
            }
        }

        @Override
        protected void onPostExecute(APIMobileAppResponse result) {
            TextView txt = findViewById(R.id.updateChangeSet);
            txt.setText(result.getChangeset());

            loader.setVisibility(View.GONE);
            updateContent.setVisibility(View.VISIBLE);

            Button start = findViewById(R.id.updateStartInstall);
            start.setOnClickListener((View v) -> {
                updateContent.setVisibility(View.GONE);
                loader.setVisibility(View.VISIBLE);
                new DownloadApkAsync().execute();
            });
        }

        @Override
        protected void onProgressUpdate(Void... values) {
        }
    }

    /**
     * Download apk file in background async)
     */
    private class DownloadApkAsync extends AsyncTask<Void, Void, byte[]> {

        @Override
        protected byte[] doInBackground(Void... params) {
            try {
                return ActivityStart.APIClient.downloadFile(Config.fileDownload);
            } catch (Exception e) {
                return null;
            }
        }

        @Override
        protected void onPostExecute(byte[] result) {
            if(result!=null) {
                String file = Config.fileSavedApk;
                String fileFull = getDownloadPath() + file;

                try {
                    File fdelete = new File(fileFull);
                    if (fdelete.exists()) {
                        fdelete.delete();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

                if (result != null) {
                    try {
                        writeByteArraysToFile(file, result);
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(cnt, "Download error", Toast.LENGTH_LONG).show();
                        startActivity(getIntent());
                        finishAffinity();
                    }

                    try {
                        final Handler handler = new Handler();
                        handler.postDelayed(() -> {
                            PackageManager pm = cnt.getPackageManager();
                            PackageInfo info = pm.getPackageArchiveInfo(fileFull, 0);
                            String map = info.packageName;

                            if (map.length() > 0) {
                                Intent promptInstall = new Intent(Intent.ACTION_VIEW)
                                        .setDataAndType(Uri.fromFile(new File(fileFull)), "application/vnd.android.package-archive");
                                promptInstall.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(promptInstall);
                            } else {
                                Toast.makeText(cnt, "Error read meta data from apk file", Toast.LENGTH_LONG).show();
                                startActivity(getIntent());
                                finishAffinity();
                            }
                        }, 5000);

                    } catch (Exception e) {
                        Toast.makeText(cnt, "Error read apk file", Toast.LENGTH_LONG).show();
                        e.printStackTrace();
                        startActivity(getIntent());
                        finishAffinity();
                    }
                }
            }else{
                updateContent.setVisibility(View.VISIBLE);
                loader.setVisibility(View.GONE);
            }
        }

        @Override
        protected void onProgressUpdate(Void... values) {

        }
    }
}
