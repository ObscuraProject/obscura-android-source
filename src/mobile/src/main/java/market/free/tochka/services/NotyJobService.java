package market.free.tochka.services;

import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;
import android.os.StrictMode;

import androidx.arch.core.util.Function;

import market.free.tochka.activity.ActivityStart;
import market.free.tochka.models.Notification;

import static market.free.tochka.tools.Debug.log;
import static market.free.tochka.tools.Notifications.generateNotification;

/**
 * Noty job service. Request all notification from background.
 */
public class NotyJobService extends JobService {
    private static final String TAG = "SyncService";

    /**
     * Schedule job.
     *
     * @param context the context
     */
    public static void scheduleJob(Context context) {
        log("cron start");
        ComponentName serviceComponent = new ComponentName(context, NotyJobService.class);
        JobInfo.Builder builder = new JobInfo.Builder(0, serviceComponent);
        builder.setMinimumLatency(60000); // wait at least
        builder.setOverrideDeadline(5 * 60000); // maximum delay
        //builder.setRequiredNetworkType(JobInfo.NETWORK_TYPE_UNMETERED); // require unmetered network
        //builder.setRequiresDeviceIdle(true); // device should be idle
        //builder.setRequiresCharging(false); // we don't care if the device is charging or not
        JobScheduler jobScheduler = context.getSystemService(JobScheduler.class);
        jobScheduler.schedule(builder.build());
    }

    @Override
    public boolean onStartJob(JobParameters params) {
        log("background request");
        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
        StrictMode.setThreadPolicy(policy);

        scheduleJob(getApplicationContext());

        Notification notShort = null;

        try{
            notShort = ActivityStart.APIClient.listNotificationShort();
        }catch (Exception e){
            e.printStackTrace();
        }
        try {
            if (ActivityStart.workData.notification == null && notShort!=null) {
                generateNotification(getApplicationContext(),"We have new message");
                return true;
            }
            if(ActivityStart.workData.notification != null && notShort != null){
                if(!ActivityStart.workData.notification.getNew_transactions().equals(notShort.getNew_transactions()) ||
                        !ActivityStart.workData.notification.getNew_private_messages().equals(notShort.getNew_private_messages()) ||
                        !ActivityStart.workData.notification.getNew_transaction_messages().equals(notShort.getNew_transaction_messages())){
                    generateNotification(getApplicationContext(),"We have new message");
                    return true;
                }
            }
        }catch (Exception e){
            e.printStackTrace();
        }

        return true;
    }


    @Override
    public boolean onStopJob(JobParameters params) {
        return true;
    }

    /**
     * The On connection established.
     */
    Function<Void, Void> onConnectionEstablished = input -> null;

    /**
     * The On connection exception.
     */
    Function<Exception, Void> onConnectionException = input -> {
        //startConnect(cnt);
        return null;
    };
}
