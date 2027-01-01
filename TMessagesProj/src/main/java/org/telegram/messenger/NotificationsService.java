/*
 * This is the source code of Telegram for Android v. 1.3.x.
 * It is licensed under GNU GPL v. 2 or later.
 * You should have received a copy of the license in this archive (see LICENSE).
 *
 * Copyright Nikolai Kudashov, 2013-2018.
 */

package org.telegram.messenger;

import android.app.Notification;
import android.app.PendingIntent;
import android.os.Build;
import androidx.core.app.NotificationChannelCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import java.util.Random;
import org.telegram.ui.LaunchActivity;
import com.kernel.osourcegram.OSourceConfig;
import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.IBinder;

public class NotificationsService extends Service {

    private static final String KEEP_ALIVE_CHANNEL = "osourcegram_push";
    private static final int KEEP_ALIVE_ID = 9999;
    private static final String[] FACES = {"⊂(◉‿◉)つ", "(｡◕‿‿◕｡)", "¯\\_(ツ)_/¯", "\\(ᵔᵕᵔ)/", "•ᴗ•", "(~‾▿‾)~", "(≧◡≦)", "(✿◠‿◠)", "(=`ω´=)"};

    @Override
    public void onCreate() {
        super.onCreate();
        ApplicationLoader.postInitApplication();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && OSourceConfig.getKeepAliveService()) {
            showKeepAliveNotification();
        }
    }

    private String face;

    private void showKeepAliveNotification() {
        if (face == null) {
            face = FACES[new Random().nextInt(FACES.length)];
        }
        NotificationManagerCompat.from(this).createNotificationChannel(new NotificationChannelCompat.Builder(KEEP_ALIVE_CHANNEL, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName("OSourceGram Push Service")
                .setLightsEnabled(false)
                .setVibrationEnabled(false)
                .setSound(null, null)
                .build());
        final Notification notification = new NotificationCompat.Builder(this, KEEP_ALIVE_CHANNEL)
                .setContentIntent(PendingIntent.getActivity(this, 0, new Intent(this, LaunchActivity.class), PendingIntent.FLAG_IMMUTABLE))
                .setSmallIcon(R.drawable.notification)
                .setShowWhen(false)
                .setOngoing(true)
                .setContentText(face)
                .setCategory(NotificationCompat.CATEGORY_STATUS)
                .build();
        try {
            startForeground(KEEP_ALIVE_ID, notification);
        } catch (Throwable e) {
            FileLog.e(e);
        }
    }

    @Override
    public void onTimeout(int startId, int fgsType) {
        super.onTimeout(startId, fgsType);
        stopSelf();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // every startForegroundService() has to be answered with startForeground(), also when the service runs already:
        // restarted by the system in the background it isn't a foreground one, and the next start would crash the client
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && OSourceConfig.getKeepAliveService()) {
            showKeepAliveNotification();
        }
        return START_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    public void onDestroy() {
        super.onDestroy();
        SharedPreferences preferences = MessagesController.getGlobalNotificationsSettings();
        if (preferences.getBoolean("pushService", true)) {
            Intent intent = new Intent("org.telegram.start");
            intent.setPackage(getPackageName());
            sendBroadcast(intent);
        }
    }
}
