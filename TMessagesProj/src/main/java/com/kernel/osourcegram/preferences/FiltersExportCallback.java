package com.kernel.osourcegram.preferences;

import android.widget.Toast;
import com.exteragram.messenger.plugins.PluginsConstants;
import java.io.IOException;
import kotlin.io.CloseableKt;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.Components.BulletinFactory;

public final class FiltersExportCallback implements Callback {
    final FiltersPreferencesActivity this$0;
    public static void m2546$r8$lambda$laIlMT0N8kWq4CInpo16Io4NaE(String str, FiltersPreferencesActivity filtersPreferencesActivity) {
        if (str == null) {
            BulletinFactory.of(filtersPreferencesActivity).createSimpleBulletin(R.raw.error, LocaleController.getString(R.string.FiltersToastFailPublish)).show();
            return;
        }
        AndroidUtilities.addToClipboard(str.concat(".txt"));
        if (AndroidUtilities.shouldShowClipboardToast()) {
            try {
                Toast.makeText(filtersPreferencesActivity.getParentActivity(), LocaleController.getString(R.string.TextCopied), 0).show();
            } catch (Exception unused) {
            }
        }
    }

    public FiltersExportCallback(FiltersPreferencesActivity filtersPreferencesActivity) {
        this.this$0 = filtersPreferencesActivity;
    }

    @Override
    public void onFailure(Call call, IOException e) {
        final FiltersPreferencesActivity filtersPreferencesActivity = this.this$0;
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public final void run() {
                BulletinFactory.of(filtersPreferencesActivity).createSimpleBulletin(R.raw.error, LocaleController.getString(R.string.FiltersToastFailFetch)).show();
            }
        });
    }

    @Override
    public void onResponse(Call call, Response response) {
        try {
            final String location = response.isSuccessful() ? response.header("Location") : null;
            CloseableKt.closeFinally(response, null);
            final FiltersPreferencesActivity filtersPreferencesActivity = this.this$0;
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public final void run() {
                    FiltersExportCallback.m2546$r8$lambda$laIlMT0N8kWq4CInpo16Io4NaE(location, filtersPreferencesActivity);
                }
            });
        } catch (Throwable th) {
            try {
                throw th;
            } catch (Throwable th2) {
                CloseableKt.closeFinally(response, th);
                throw th2;
            }
        }
    }
}
