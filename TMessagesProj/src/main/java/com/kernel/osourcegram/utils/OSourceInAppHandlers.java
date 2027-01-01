package com.kernel.osourcegram.utils;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.text.TextUtils;
import com.exteragram.messenger.badges.BadgesController;
import com.exteragram.messenger.utils.network.RemoteUtils;
import com.kernel.osourcegram.OSourceConfig;
import com.kernel.osourcegram.OSourceConstants;
import com.kernel.osourcegram.preferences.OSourceMainPreferencesActivity;
import com.kernel.osourcegram.preferences.FiltersListPreferencesActivity;
import com.kernel.osourcegram.preferences.FiltersPreferencesActivity;
import com.kernel.osourcegram.preferences.utils.DatabaseImportExportBottomSheet;
import com.kernel.osourcegram.utils.android.AudioOutputManager;
import com.kernel.osourcegram.utils.android.OSourceVendorUtils;
import com.kernel.osourcegram.utils.filters.OSourceFilterUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import okhttp3.HttpUrl;
import org.telegram.tlgen.*;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.browser.Browser;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Cells.BaseCell;
import org.telegram.ui.Cells.ChatMessageCell;
import org.telegram.ui.Cells.EmptyCell;
import org.telegram.ui.ChatActivity;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.LaunchActivity;
import org.telegram.ui.PhotoViewer;

public class OSourceInAppHandlers {
    private static final String LINK_PREFIX = "tg://osource";
    private static final HashSet<String> dangerous = new HashSet<>();
    private static final HashMap<String, Integer> jumpscares = new HashMap<>();
    private static final String jumpscaresChannel;
    public static class AnonymousClass1 extends Browser.Progress {
        final boolean val$isUnclosableFinal;
        final AudioOutputManager val$manager;
        final Integer val$messageId;

        public static void $r8$lambda$Nc6Zhfm7WaysPVqYwdqanBH5z1w(AlertDialog alertDialog, AudioOutputManager audioOutputManager, final ChatActivity chatActivity) {
            try {
                alertDialog.dismiss();
            } catch (Exception unused) {
            }
            try {
                audioOutputManager.decreaseVolume();
            } catch (Exception unused2) {
            }
            try {
                audioOutputManager.afterPlay();
            } catch (Exception unused3) {
            }
            try {
                PhotoViewer.getInstance().closePhoto(true, false);
            } catch (Exception unused4) {
            }
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public final void run() {
                    chatActivity.finishFragment(true);
                }
            }, 150L);
        }

        public static void $r8$lambda$kkWLZEcmuSxemn_G5sNfERr9ShQ(boolean z, final AudioOutputManager audioOutputManager, Integer num) {
            if (z) {
                try {
                    audioOutputManager.increaseVolume();
                } catch (Exception unused) {
                }
            }
            try {
                final ChatActivity chatActivity = (ChatActivity) LaunchActivity.getLastFragment();
                BaseCell baseCellFindMessageCell = chatActivity.findMessageCell(num.intValue(), false);
                if (z) {
                    chatActivity.openPhotoViewerForMessage((ChatMessageCell) baseCellFindMessageCell, ((ChatMessageCell) baseCellFindMessageCell).getMessageObject());
                } else {
                    chatActivity.setHighlightMessageId(num.intValue());
                }
                double duration = ((ChatMessageCell) baseCellFindMessageCell).getMessageObject().getDuration();
                final AlertDialog alertDialog = new AlertDialog(chatActivity.getContext(), 2);
                alertDialog.setCanceledOnTouchOutside(false);
                alertDialog.setCancelable(false);
                alertDialog.setCanCancel(false);
                alertDialog.setContentView(new EmptyCell(chatActivity.getContext()));
                if (z) {
                    alertDialog.show();
                }
                alertDialog.setContentView(new EmptyCell(chatActivity.getContext()));
                if (z) {
                    AndroidUtilities.runOnUIThread(new Runnable() {
                        @Override
                        public final void run() {
                            OSourceInAppHandlers.AnonymousClass1.$r8$lambda$Nc6Zhfm7WaysPVqYwdqanBH5z1w(alertDialog, audioOutputManager, chatActivity);
                        }
                    }, (((long) ((int) duration)) * 1000) + 500);
                }
            } catch (Exception unused2) {
            }
        }

        public AnonymousClass1(boolean z, AudioOutputManager audioOutputManager, Integer num) {
            this.val$isUnclosableFinal = z;
            this.val$manager = audioOutputManager;
            this.val$messageId = num;
        }

        @Override
        public void end(boolean z) {
            final boolean z2 = this.val$isUnclosableFinal;
            final AudioOutputManager audioOutputManager = this.val$manager;
            final Integer num = this.val$messageId;
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public final void run() {
                    OSourceInAppHandlers.AnonymousClass1.$r8$lambda$kkWLZEcmuSxemn_G5sNfERr9ShQ(z2, audioOutputManager, num);
                }
            }, 700L);
        }
    }

    static {
        ArrayList<String> stringListConfigValue = RemoteUtils.getStringListConfigValue("jumpscares_k", OSourceConstants.DEFAULT_JUMPSCARES_KEYS);
        ArrayList<String> stringListConfigValue2 = RemoteUtils.getStringListConfigValue("jumpscares_v", OSourceConstants.DEFAULT_JUMPSCARES_VALUES);
        for (int i = 0; i < stringListConfigValue.size(); i++) {
            try {
                jumpscares.put(stringListConfigValue.get(i), Integer.valueOf(stringListConfigValue2.get(i)));
            } catch (Exception unused) {
            }
        }
        jumpscaresChannel = RemoteUtils.getStringConfigValue("jumpscares_channel", "ayugram_easter");
        Iterator<String> it = jumpscares.keySet().iterator();
        while (it.hasNext()) {
            dangerous.add((LINK_PREFIX + it.next()).toLowerCase(Locale.ROOT));
        }
        HashSet<String> hashSet = dangerous;
        hashSet.add("tg://osource/push");
        hashSet.add("tg://osource/pushes");
    }

    public static boolean canProceedWithDangerous(MessageObject messageObject) {
        if (messageObject.isOutOwner()) {
            return true;
        }
        return canProceedWithDangerous(messageObject.getFromPeerObject());
    }

    public static boolean canProceedWithDangerous(TLObject tLObject) {
        if (tLObject instanceof TLGen_User) {
            TLGen_User user = (TLGen_User) tLObject;
            BadgesController badgesController = BadgesController.INSTANCE;
            return badgesController.isDeveloper(user) || badgesController.isOSourceModerator(user);
        }
        if (tLObject instanceof TLGen_Chat) {
            return BadgesController.INSTANCE.isExtera((TLGen_Chat) tLObject);
        }
        return false;
    }

    public static void handleOSource(BaseFragment baseFragment) {
        if (baseFragment == null) {
            return;
        }
        BulletinFactory.of(baseFragment).createSimpleBulletin(R.raw.info, LocaleController.getString(R.string.SecretMessageTecno)).show();
    }

    public static void handleOSourcePath(String str, BaseFragment baseFragment) {
        boolean z;
        if (!str.startsWith(LINK_PREFIX)) {
            return;
        }
        String strReplace = str.substring(LINK_PREFIX.length());
        if (TextUtils.isEmpty(strReplace)) {
            handleOSource(baseFragment);
        } else if (strReplace.equals("/settings") || strReplace.equals("/preferences") || strReplace.equals("/prefs")) {
            baseFragment.presentFragment(new OSourceMainPreferencesActivity());
        } else if (strReplace.equals("/filters")) {
            baseFragment.presentFragment(new FiltersPreferencesActivity());
        } else if (strReplace.startsWith("/filters/import/")) {
            HttpUrl link = HttpUrl.parse("https://" + strReplace.substring("/filters/import/".length()));
            if (link != null && link.username().isEmpty() && link.password().isEmpty() && link.port() == 443
                    && RemoteUtils.getStringSetConfigValue("allowed_paste_services", OSourceConstants.ALLOWED_PASTE_SERVICES).contains(link.host())) {
                OSourceFilterUtils.importFromAllowedLink(baseFragment, link.toString());
            }
        } else if (strReplace.startsWith("/filter/")) {
            String strReplace2 = strReplace.substring("/filter/".length());
            if (!TextUtils.isEmpty(strReplace2)) {
                try {
                    baseFragment.presentFragment(new FiltersListPreferencesActivity(Long.valueOf(Long.parseLong(strReplace2))));
                } catch (Exception unused) {
                    return;
                }
            }
        } else if (strReplace.equals("/db_export")) {
            new DatabaseImportExportBottomSheet(baseFragment, true).showIfPossible();
        } else if (strReplace.equals("/db_import")) {
            new DatabaseImportExportBottomSheet(baseFragment, false).showIfPossible();
        }
        HashMap<String, Integer> map = jumpscares;
        if (map.containsKey(strReplace)) {
            Integer num = map.get(strReplace);
            if (num == null) {
                return;
            }
            try {
                BadgesController badgesController = BadgesController.INSTANCE;
                z = (badgesController.isDeveloper(UserConfig.getInstance(UserConfig.selectedAccount).getCurrentUser()) || badgesController.isOSourceModerator(UserConfig.getInstance(UserConfig.selectedAccount).getCurrentUser())) ? false : true;
            } catch (Exception unused2) {
                return;
            }
            AudioOutputManager audioOutputManager = new AudioOutputManager(baseFragment.getContext());
            if (z) {
                try {
                    audioOutputManager.beforePlay();
                } catch (Exception unused3) {
                }
            }
            Browser.openUrl(baseFragment.getContext(), Uri.parse("https://t.me/" + jumpscaresChannel + "/" + num), false, false, new AnonymousClass1(z, audioOutputManager, num));
        }
        if (strReplace.equals("/pushes") || strReplace.equals("/push")) {
            OSourceConfig.setKeepAliveService(true);
            for (int i = 0; i < 16; i++) {
                SharedPreferences.Editor editorEdit = MessagesController.getNotificationsSettings(i).edit();
                editorEdit.putBoolean("pushService", true);
                editorEdit.putBoolean("pushConnection", true);
                editorEdit.apply();
            }
            if (Build.VERSION.SDK_INT >= 33) {
                try {
                    LaunchActivity.instance.requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
                } catch (Throwable unused4) {
                }
            }
            BulletinFactory.of(baseFragment).createSimpleBulletin(R.raw.info, LocaleController.getString(R.string.UtilityRestartRequired)).show();
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public final void run() {
                    OSourceUtils.killApplication(LaunchActivity.instance);
                }
            }, 5500L);
        }
    }

    public static void handleNekogram(BaseFragment baseFragment) {
        BulletinFactory.of(baseFragment).createSimpleBulletin(R.raw.error, LocaleController.getString(R.string.SecretMessageNekogram) + " Meow :3").show();
    }

    public static void handleXiaomi(BaseFragment baseFragment) {
        if (baseFragment == null) {
            return;
        }
        if (OSourceVendorUtils.isMIUI() || OSourceVendorUtils.isHyperOS()) {
            BulletinFactory.of(baseFragment).createSimpleBulletin(R.raw.info, LocaleController.getString(R.string.SecretMessageXiaomiFailure)).show();
            Intent intent = new Intent("android.intent.action.DELETE");
            intent.setData(Uri.parse("package:" + ApplicationLoader.applicationContext.getPackageName()));
            intent.addFlags(268435456);
            ApplicationLoader.applicationContext.startActivity(intent);
            return;
        }
        if (!OSourceVendorUtils.isXiaomi()) {
            BulletinFactory.of(baseFragment).createSimpleBulletin(R.raw.info, LocaleController.getString(R.string.SecretMessageXiaomiSuccess)).show();
        } else {
            BulletinFactory.of(baseFragment).createSimpleBulletin(R.raw.info, LocaleController.getString(R.string.SecretMessageXiaomiWarning)).show();
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public final void run() {
                    OSourceUtils.killApplication(LaunchActivity.instance);
                }
            }, 5000L);
        }
    }

    public static boolean isDangerous(String str) {
        if (!str.startsWith("tg://")) {
            return false;
        }
        if (str.contains("?")) {
            str = str.substring(0, str.indexOf("?"));
        }
        return dangerous.contains(str.toLowerCase(Locale.ROOT));
    }
}
