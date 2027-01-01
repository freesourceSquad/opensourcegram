package com.kernel.osourcegram.utils.filters;

import org.telegram.messenger.FileLog;
import android.content.DialogInterface;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.kernel.osourcegram.OSourceConfig;
import com.kernel.osourcegram.controllers.OSourceFilterCacheController;
import com.kernel.osourcegram.database.OSourceData;
import com.kernel.osourcegram.database.entities.RegexFilter;
import com.kernel.osourcegram.database.entities.RegexFilterGlobalExclusion;
import com.kernel.osourcegram.preferences.FiltersPreferencesActivity;
import com.kernel.osourcegram.preferences.utils.FiltersImportBottomSheet;
import com.kernel.osourcegram.utils.OSourceMessageUtils;
import com.kernel.osourcegram.utils.network.OSourceRequestUtils;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.DialogObject;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.TLObject;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.BulletinFactory;

public class OSourceFilterUtils {
    private static final int BACKUP_VERSION = 2;
    private static final Object SHADOW_BAN_LOCK = new Object();
    private static volatile Set<Long> shadowBanList;
    public static class AnonymousClass1 implements Callback {
        final DialogInterface val$dialog;
        final BaseFragment val$fragment;
        final String val$link;

        public static void $r8$lambda$MpPkVdrQWMj0sCIWX0lWBH9iXAk(DialogInterface dialogInterface, String str, BaseFragment baseFragment, String str2) {
            if (dialogInterface != null) {
                dialogInterface.dismiss();
            }
            if (str == null) {
                BulletinFactory.of(baseFragment).createSimpleBulletin(R.raw.error, LocaleController.getString(R.string.FiltersToastFailImport)).show();
            } else {
                OSourceFilterUtils.importFilters(baseFragment, str);
                OSourceConfig.getEditor().putString("lastFiltersImportLink", str2).apply();
            }
        }

        public static void $r8$lambda$h1L_As4WDVB8q5t84qKLOyGgKFU(DialogInterface dialogInterface, BaseFragment baseFragment) {
            if (dialogInterface != null) {
                dialogInterface.dismiss();
            }
            BulletinFactory.of(baseFragment).createSimpleBulletin(R.raw.error, LocaleController.getString(R.string.FiltersToastFailFetch)).show();
        }

        public AnonymousClass1(DialogInterface dialogInterface, BaseFragment baseFragment, String str) {
            this.val$dialog = dialogInterface;
            this.val$fragment = baseFragment;
            this.val$link = str;
        }

        @Override
        public void onFailure(Call call, IOException iOException) {
            final DialogInterface dialogInterface = this.val$dialog;
            final BaseFragment baseFragment = this.val$fragment;
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public final void run() {
                    OSourceFilterUtils.AnonymousClass1.$r8$lambda$h1L_As4WDVB8q5t84qKLOyGgKFU(dialogInterface, baseFragment);
                }
            });
        }

        @Override
        public void onResponse(Call call, Response response) {
            String body = null;
            try (Response closing = response) {
                ResponseBody responseBody = closing.body();
                if (closing.isSuccessful() && responseBody != null) {
                    body = responseBody.string();
                }
            } catch (IOException e) {
                FileLog.e(e);
            }
            final String strString = body;
            final DialogInterface dialogInterface = this.val$dialog;
            final BaseFragment baseFragment = this.val$fragment;
            final String str = this.val$link;
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public final void run() {
                    OSourceFilterUtils.AnonymousClass1.$r8$lambda$MpPkVdrQWMj0sCIWX0lWBH9iXAk(dialogInterface, strString, baseFragment, str);
                }
            });
        }
    }

    public static class ApplyChanges {
        public ArrayList<RegexFilter> filtersOverrides;
        public ArrayList<RegexFilterGlobalExclusion> newExclusions;
        public ArrayList<RegexFilter> newFilters;
        public HashMap<Long, String> peersToBeResolved;
        public ArrayList<RegexFilterGlobalExclusion> removeExclusions;
        public ArrayList<String> removeFiltersById;
    }

    public static class Backup {
        public List<BackupExclusion> exclusions;
        public List<RegexFilter> filters;
        public HashMap<Long, String> peers;
        public List<BackupExclusion> removeExclusions;
        public List<String> removeFiltersById;
        public int version;

        public static class BackupExclusion {
            public long dialogId;
            public String filterId;
        }
    }
    public static boolean m2760$r8$lambda$8gSkeXefGTxyDhYwMUXTWi5Ouw(Backup.BackupExclusion backupExclusion, RegexFilterGlobalExclusion regexFilterGlobalExclusion) {
        return regexFilterGlobalExclusion.filterId.equals(UUID.fromString(backupExclusion.filterId)) && regexFilterGlobalExclusion.dialogId == backupExclusion.dialogId;
    }

    public static Backup.BackupExclusion $r8$lambda$Qzm4nwBT2nA_WA7VpamsNR_Jwqw(RegexFilterGlobalExclusion regexFilterGlobalExclusion) {
        Backup.BackupExclusion backupExclusion = new Backup.BackupExclusion();
        backupExclusion.dialogId = regexFilterGlobalExclusion.dialogId;
        backupExclusion.filterId = regexFilterGlobalExclusion.filterId.toString();
        return backupExclusion;
    }
    public static boolean m2761$r8$lambda$eLCQ8gBYVTuK_2xHFhdQM79rG8(Backup.BackupExclusion backupExclusion, RegexFilterGlobalExclusion regexFilterGlobalExclusion) {
        return regexFilterGlobalExclusion.filterId.toString().equals(backupExclusion.filterId) && regexFilterGlobalExclusion.dialogId == backupExclusion.dialogId;
    }

    public static RegexFilterGlobalExclusion $r8$lambda$oMDHoEa8gQchUjjIWpyNSFlj5O8(Backup.BackupExclusion backupExclusion) {
        RegexFilterGlobalExclusion regexFilterGlobalExclusion = new RegexFilterGlobalExclusion();
        regexFilterGlobalExclusion.filterId = UUID.fromString(backupExclusion.filterId);
        regexFilterGlobalExclusion.dialogId = backupExclusion.dialogId;
        return regexFilterGlobalExclusion;
    }

    public static void $r8$lambda$u4L87AoxRLUeC7NACQjsjzsK2Mw(BaseFragment baseFragment) {
        if (baseFragment instanceof FiltersPreferencesActivity) {
            ((FiltersPreferencesActivity) baseFragment).onResume();
        }
    }

    static {
        reloadShadowBan();
    }

    public static void addShadowBan(long j) {
        synchronized (SHADOW_BAN_LOCK) {
            try {
                HashSet hashSet = new HashSet(shadowBanList);
                if (hashSet.add(Long.valueOf(j))) {
                    publishShadowBanList(hashSet);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public static void applyChanges(ApplyChanges applyChanges) {
        if (applyChanges == null) {
            return;
        }
        int i = 0;
        if (!applyChanges.newFilters.isEmpty()) {
            ArrayList<RegexFilter> arrayList = applyChanges.newFilters;
            int size = arrayList.size();
            int i2 = 0;
            while (i2 < size) {
                RegexFilter regexFilter = arrayList.get(i2);
                i2++;
                OSourceData.getRegexFilterDao().insert(regexFilter);
            }
        }
        if (!applyChanges.removeFiltersById.isEmpty()) {
            ArrayList<String> arrayList2 = applyChanges.removeFiltersById;
            int size2 = arrayList2.size();
            int i3 = 0;
            while (i3 < size2) {
                String str = arrayList2.get(i3);
                i3++;
                OSourceData.getRegexFilterDao().delete(UUID.fromString(str));
            }
        }
        if (!applyChanges.filtersOverrides.isEmpty()) {
            ArrayList<RegexFilter> arrayList3 = applyChanges.filtersOverrides;
            int size3 = arrayList3.size();
            int i4 = 0;
            while (i4 < size3) {
                RegexFilter regexFilter2 = arrayList3.get(i4);
                i4++;
                OSourceData.getRegexFilterDao().update(regexFilter2);
            }
        }
        if (!applyChanges.newExclusions.isEmpty()) {
            ArrayList<RegexFilterGlobalExclusion> arrayList4 = applyChanges.newExclusions;
            int size4 = arrayList4.size();
            int i5 = 0;
            while (i5 < size4) {
                RegexFilterGlobalExclusion regexFilterGlobalExclusion = arrayList4.get(i5);
                i5++;
                OSourceData.getRegexFilterDao().insertExclusion(regexFilterGlobalExclusion);
            }
        }
        if (!applyChanges.removeExclusions.isEmpty()) {
            ArrayList<RegexFilterGlobalExclusion> arrayList5 = applyChanges.removeExclusions;
            int size5 = arrayList5.size();
            while (i < size5) {
                RegexFilterGlobalExclusion regexFilterGlobalExclusion2 = arrayList5.get(i);
                i++;
                RegexFilterGlobalExclusion regexFilterGlobalExclusion3 = regexFilterGlobalExclusion2;
                OSourceData.getRegexFilterDao().deleteExclusion(regexFilterGlobalExclusion3.dialogId, regexFilterGlobalExclusion3.filterId);
            }
        }
        if (!applyChanges.peersToBeResolved.isEmpty()) {
            OSourceRequestUtils.resolveAllChats(applyChanges.peersToBeResolved);
        }
        OSourceFilterCacheController.rebuildCache();
    }

    public static String export() {
        TLObject dialogInAnyWay;
        String publicUsername;
        Gson gsonCreate = new GsonBuilder().setPrettyPrinting().serializeNulls().create();
        Backup backup = new Backup();
        backup.version = 2;
        backup.filters = OSourceData.getRegexFilterDao().getAll();
        backup.exclusions = (List) OSourceData.getRegexFilterDao().getAllExclusions().stream().map(new Function() {
            @Override
            public final Object apply(Object obj) {
                return OSourceFilterUtils.$r8$lambda$Qzm4nwBT2nA_WA7VpamsNR_Jwqw((RegexFilterGlobalExclusion) obj);
            }
        }).collect(Collectors.toList());
        backup.peers = new HashMap<>();
        for (RegexFilter regexFilter : backup.filters) {
            Long l = regexFilter.dialogId;
            if (l != null && (dialogInAnyWay = OSourceMessageUtils.getDialogInAnyWay(l.longValue(), Integer.valueOf(UserConfig.selectedAccount), false)) != null && (publicUsername = DialogObject.getPublicUsername(dialogInAnyWay)) != null) {
                backup.peers.put(regexFilter.dialogId, "@".concat(publicUsername));
            }
        }
        return gsonCreate.toJson(backup);
    }

    private static boolean filterEquals(RegexFilter regexFilter, RegexFilter regexFilter2) {
        return regexFilter.id.equals(regexFilter2.id) && regexFilter.text.equals(regexFilter2.text) && regexFilter.caseInsensitive == regexFilter2.caseInsensitive && regexFilter.reversed == regexFilter2.reversed && Objects.equals(regexFilter.dialogId, regexFilter2.dialogId) && regexFilter.enabled == regexFilter2.enabled;
    }

    public static Set<Long> getShadowBanList() {
        return shadowBanList;
    }

    public static void importFilters(final BaseFragment baseFragment, String str) {
        ApplyChanges applyChangesPrepareChanges = prepareChanges(str);
        if (applyChangesPrepareChanges == null) {
            BulletinFactory.of(baseFragment).createSimpleBulletin(R.raw.error, LocaleController.getString(R.string.FiltersToastFailImport)).show();
            return;
        }
        if (applyChangesPrepareChanges.newFilters.isEmpty() && applyChangesPrepareChanges.removeFiltersById.isEmpty() && applyChangesPrepareChanges.filtersOverrides.isEmpty() && applyChangesPrepareChanges.newExclusions.isEmpty() && applyChangesPrepareChanges.removeExclusions.isEmpty() && applyChangesPrepareChanges.peersToBeResolved.isEmpty()) {
            BulletinFactory.of(baseFragment).createSimpleBulletin(R.raw.error, LocaleController.getString(R.string.FiltersToastFailNoChanges)).show();
        } else {
            new FiltersImportBottomSheet(baseFragment, applyChangesPrepareChanges, new Runnable() {
                @Override
                public final void run() {
                    OSourceFilterUtils.$r8$lambda$u4L87AoxRLUeC7NACQjsjzsK2Mw(baseFragment);
                }
            }).show();
        }
    }

    public static void importFromLink(DialogInterface dialogInterface, BaseFragment baseFragment, String str) {
        if (str.isEmpty()) {
            BulletinFactory.of(baseFragment).createSimpleBulletin(R.raw.error, LocaleController.getString(R.string.FiltersToastFailFetch)).show();
        } else {
            new OkHttpClient.Builder().followRedirects(true).build().newCall(new Request.Builder().url(str).build()).enqueue(new AnonymousClass1(dialogInterface, baseFragment, str));
        }
    }

    /** For links that come from chats and other apps: the host is already checked, so redirects are not followed. */
    public static void importFromAllowedLink(BaseFragment baseFragment, String str) {
        new OkHttpClient.Builder().followRedirects(false).followSslRedirects(false).build().newCall(new Request.Builder().url(str).build()).enqueue(new AnonymousClass1(null, baseFragment, str));
    }

    public static boolean isShadowBanned(long j) {
        return shadowBanList.contains(Long.valueOf(j));
    }

    public static ApplyChanges prepareChanges(String str) {
        try {
            Backup backup = (Backup) new GsonBuilder().setPrettyPrinting().serializeNulls().create().fromJson(str, Backup.class);
            if (backup != null && backup.version <= 2) {
                final List<RegexFilter> all = OSourceData.getRegexFilterDao().getAll();
                final List<RegexFilterGlobalExclusion> allExclusions = OSourceData.getRegexFilterDao().getAllExclusions();
                LinkedHashMap linkedHashMap = new LinkedHashMap();
                ArrayList<String> arrayList = new ArrayList<>();
                ArrayList<RegexFilter> arrayList2 = new ArrayList<>();
                ArrayList<RegexFilterGlobalExclusion> arrayList3 = new ArrayList<>();
                ArrayList<RegexFilterGlobalExclusion> arrayList4 = new ArrayList<>();
                HashMap<Long, String> map = new HashMap<>();
                List<RegexFilter> list = backup.filters;
                if (list != null) {
                    for (final RegexFilter regexFilter : list) {
                        RegexFilter regexFilterOrElse = all.stream().filter(existing -> existing.id.equals(regexFilter.id)).findFirst().orElse(null);
                        if (regexFilterOrElse == null) {
                            linkedHashMap.put(regexFilter.id, regexFilter);
                        } else if (!filterEquals(regexFilterOrElse, regexFilter)) {
                            arrayList2.add(regexFilter);
                        }
                    }
                }
                List<Backup.BackupExclusion> list2 = backup.exclusions;
                if (list2 != null) {
                    for (final Backup.BackupExclusion backupExclusion : list2) {
                        if (allExclusions.stream().filter(new Predicate() {
                            @Override
                            public final boolean test(Object obj) {
                                return OSourceFilterUtils.m2761$r8$lambda$eLCQ8gBYVTuK_2xHFhdQM79rG8(backupExclusion, (RegexFilterGlobalExclusion) obj);
                            }
                        }).findFirst().orElse(null) == null) {
                            RegexFilterGlobalExclusion regexFilterGlobalExclusion = new RegexFilterGlobalExclusion();
                            regexFilterGlobalExclusion.filterId = UUID.fromString(backupExclusion.filterId);
                            regexFilterGlobalExclusion.dialogId = backupExclusion.dialogId;
                            arrayList3.add(regexFilterGlobalExclusion);
                        }
                    }
                }
                List<String> list3 = backup.removeFiltersById;
                if (list3 != null) {
                    arrayList.addAll((Collection) list3.stream().filter(id -> all.stream().anyMatch(existing -> existing.id.equals(UUID.fromString(id)))).collect(Collectors.toList()));
                }
                List<Backup.BackupExclusion> list4 = backup.removeExclusions;
                if (list4 != null) {
                    arrayList4.addAll((Collection) list4.stream().filter(new Predicate() {
                        @Override
                        public final boolean test(Object obj) {
                            return allExclusions.stream().anyMatch(new Predicate() {
                                @Override
                                public final boolean test(Object obj2) {
                                    return OSourceFilterUtils.m2760$r8$lambda$8gSkeXefGTxyDhYwMUXTWi5Ouw((Backup.BackupExclusion) obj, (RegexFilterGlobalExclusion) obj2);
                                }
                            });
                        }
                    }).map(new Function() {
                        @Override
                        public final Object apply(Object obj) {
                            return OSourceFilterUtils.$r8$lambda$oMDHoEa8gQchUjjIWpyNSFlj5O8((OSourceFilterUtils.Backup.BackupExclusion) obj);
                        }
                    }).collect(Collectors.toList()));
                }
                HashMap<Long, String> map2 = backup.peers;
                if (map2 != null) {
                    for (Map.Entry<Long, String> entry : map2.entrySet()) {
                        if (OSourceMessageUtils.getDialogInAnyWay(entry.getKey().longValue(), Integer.valueOf(UserConfig.selectedAccount), false) == null) {
                            map.put(entry.getKey(), entry.getValue());
                        }
                    }
                }
                ApplyChanges applyChanges = new ApplyChanges();
                applyChanges.newFilters = new ArrayList<>(linkedHashMap.values());
                applyChanges.removeFiltersById = arrayList;
                applyChanges.filtersOverrides = arrayList2;
                applyChanges.newExclusions = arrayList3;
                applyChanges.removeExclusions = arrayList4;
                applyChanges.peersToBeResolved = map;
                return applyChanges;
            }
        } catch (JsonSyntaxException unused) {
        }
        return null;
    }

    private static void publishShadowBanList(Set<Long> set) {
        Set<Long> setUnmodifiableSet = Collections.unmodifiableSet(set);
        shadowBanList = setUnmodifiableSet;
        OSourceConfig.setShadowBanList((Set) setUnmodifiableSet.stream().map(String::valueOf).collect(Collectors.toSet()));
    }

    public static void reloadShadowBan() {
        synchronized (SHADOW_BAN_LOCK) {
            HashSet hashSet = new HashSet();
            Iterator<String> it = OSourceConfig.getShadowBanList().iterator();
            while (it.hasNext()) {
                try {
                    long j = Long.parseLong(it.next());
                    if (j != 0) {
                        hashSet.add(Long.valueOf(j));
                    }
                } catch (NumberFormatException unused) {
                }
            }
            shadowBanList = Collections.unmodifiableSet(hashSet);
        }
    }

    public static void removeShadowBan(long j) {
        synchronized (SHADOW_BAN_LOCK) {
            try {
                HashSet hashSet = new HashSet(shadowBanList);
                if (hashSet.remove(Long.valueOf(j))) {
                    publishShadowBanList(hashSet);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }
}
