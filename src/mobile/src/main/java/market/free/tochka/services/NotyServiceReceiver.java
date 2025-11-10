package market.free.tochka.services;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Noty service receiver.
 */
public class NotyServiceReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        NotyJobService.scheduleJob(context);
    }
}
