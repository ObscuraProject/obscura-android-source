package market.free.tochka.tools;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import androidx.core.app.NotificationCompat;

import market.free.tochka.activity.ActivityCalc;
import market.free.tochka.activity.ActivityStart;
import market.free.tochka.R;

/**
 * Notifications helper class. For fast show notification in tray, and show toast.
 */
public class Notifications {
    /**
     * Set send notification
     */
    public static void setNotify(final Context context, String title, String subject){
        Intent intent2 = new Intent(context, ActivityStart.class);
        PendingIntent pIntent = PendingIntent.getActivity(context, (int) System.currentTimeMillis(), intent2, 0);
        Notification notification = new Notification();
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(context.NOTIFICATION_SERVICE);

        Notification.Builder noti = new Notification.Builder(context);
        noti.setContentTitle(title);
        noti.setContentText(subject).setSmallIcon(R.mipmap.ic_launcher);
        noti.setContentIntent(pIntent);
        noti.setAutoCancel(true);
        notification = noti.build();

        notificationManager.notify(0, notification);
    }

    /**
     * Set toast.
     *
     * @param cnt     the cnt
     * @param text    the text
     * @param howlong the howlong
     */
    public static void setToast(final Context cnt, String text, int howlong){
        if (howlong == 0) {
            Toast.makeText(cnt, text, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(cnt, text, Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Generate notification.
     */
    public static void generateNotification(Context context, String message) {

        NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(context)
                .setSmallIcon(R.mipmap.ic_launcher) // notification icon
                .setContentTitle("Tochka!") // title for notification
                .setContentText(message) // message for notification
                .setAutoCancel(true); // clear notification after click
        Intent intent = new Intent(context, ActivityCalc.class);
        PendingIntent pi = PendingIntent.getActivity(context, 0, intent, Intent.FLAG_ACTIVITY_NEW_TASK);
        mBuilder.setContentIntent(pi);
        NotificationManager mNotificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        mNotificationManager.notify(0, mBuilder.build());
    }
}
