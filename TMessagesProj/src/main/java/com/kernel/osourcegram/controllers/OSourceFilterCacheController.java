package com.kernel.osourcegram.controllers;

import android.text.TextUtils;
import android.util.LongSparseArray;
import com.kernel.osourcegram.OSourceConstants;
import com.kernel.osourcegram.database.OSourceData;
import com.kernel.osourcegram.database.entities.RegexFilter;
import com.kernel.osourcegram.database.entities.RegexFilterGlobalExclusion;
import com.kernel.osourcegram.utils.OSourceLog;
import com.kernel.osourcegram.utils.ThreadSafeLongSparseArray;
import com.kernel.osourcegram.utils.filters.HashablePattern;
import com.kernel.osourcegram.utils.filters.ReversiblePattern;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import org.telegram.messenger.BaseController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.UserConfig;

public class OSourceFilterCacheController extends BaseController {
    private static final OSourceFilterCacheController[] Instance = new OSourceFilterCacheController[16];
    private volatile LongSparseArray<HashSet<HashablePattern>> exclusionsByDialogId;
    private volatile ThreadSafeLongSparseArray<ConcurrentHashMap<Long, Boolean>> filteredGroups;
    private volatile ThreadSafeLongSparseArray<ConcurrentHashMap<Integer, Boolean>> filteredMessages;
    private volatile LongSparseArray<ArrayList<ReversiblePattern>> patternsByDialogId;
    private volatile ArrayList<HashablePattern> sharedPatterns;

    public OSourceFilterCacheController(int i) {
        super(i);
        this.filteredMessages = new ThreadSafeLongSparseArray<>();
        this.filteredGroups = new ThreadSafeLongSparseArray<>();
    }

    private static LongSparseArray<HashSet<HashablePattern>> buildExclusions(List<RegexFilterGlobalExclusion> list, ArrayList<HashablePattern> arrayList) {
        HashablePattern hashablePattern;
        LongSparseArray<HashSet<HashablePattern>> longSparseArray = new LongSparseArray<>();
        for (RegexFilterGlobalExclusion regexFilterGlobalExclusion : list) {
            HashSet<HashablePattern> hashSet = longSparseArray.get(regexFilterGlobalExclusion.dialogId);
            if (hashSet == null) {
                hashSet = new HashSet<>();
                longSparseArray.put(regexFilterGlobalExclusion.dialogId, hashSet);
            }
            int size = arrayList.size();
            int i = 0;
            do {
                if (i >= size) {
                    hashablePattern = null;
                    break;
                }
                HashablePattern hashablePattern2 = arrayList.get(i);
                i++;
                hashablePattern = hashablePattern2;
            } while (!hashablePattern.getId().equals(regexFilterGlobalExclusion.filterId));
            if (hashablePattern != null) {
                hashSet.add(hashablePattern);
            }
        }
        return longSparseArray;
    }

    public static OSourceFilterCacheController getInstance(int i) {
        OSourceFilterCacheController osourceFilterCacheController;
        OSourceFilterCacheController[] osourceFilterCacheControllerArr = Instance;
        OSourceFilterCacheController osourceFilterCacheController2 = osourceFilterCacheControllerArr[i];
        if (osourceFilterCacheController2 != null) {
            return osourceFilterCacheController2;
        }
        synchronized (OSourceFilterCacheController.class) {
            try {
                osourceFilterCacheController = osourceFilterCacheControllerArr[i];
                if (osourceFilterCacheController == null) {
                    osourceFilterCacheController = new OSourceFilterCacheController(i);
                    osourceFilterCacheControllerArr[i] = osourceFilterCacheController;
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return osourceFilterCacheController;
    }

    private Boolean isFilteredGroup(MessageObject messageObject, MessageObject.GroupedMessages groupedMessages) {
        ConcurrentHashMap<Long, Boolean> map;
        if (groupedMessages == null || (map = this.filteredGroups.get(messageObject.getDialogId())) == null || map.isEmpty()) {
            return null;
        }
        return map.get(Long.valueOf(groupedMessages.groupId));
    }

    private Boolean isFilteredSingle(MessageObject messageObject) {
        ConcurrentHashMap<Integer, Boolean> map = this.filteredMessages.get(messageObject.getDialogId());
        if (map == null || map.isEmpty()) {
            return null;
        }
        return map.get(Integer.valueOf(messageObject.getId()));
    }

    public static void rebuildCache() {
        synchronized (OSourceFilterCacheController.class) {
            try {
                List<RegexFilter> all = OSourceData.getRegexFilterDao().getAll();
                List<RegexFilterGlobalExclusion> allExclusions = OSourceData.getRegexFilterDao().getAllExclusions();
                ArrayList<HashablePattern> arrayList = new ArrayList<>();
                LongSparseArray<ArrayList<ReversiblePattern>> longSparseArray = new LongSparseArray<>();
                for (RegexFilter regexFilter : all) {
                    if (regexFilter.enabled && !TextUtils.isEmpty(regexFilter.text)) {
                        final Pattern patternCompile;
                        try {
                            patternCompile = Pattern.compile(regexFilter.text, regexFilter.caseInsensitive ? 10 : 8);
                        } catch (Exception e) {
                            // an imported filter may be broken, the others still work
                            OSourceLog.e(e);
                            continue;
                        }
                        Long l = regexFilter.dialogId;
                        if (l != null) {
                            ArrayList<ReversiblePattern> arrayList2 = longSparseArray.get(l.longValue());
                            if (arrayList2 == null) {
                                arrayList2 = new ArrayList<>();
                                longSparseArray.put(regexFilter.dialogId.longValue(), arrayList2);
                            }
                            arrayList2.add(new ReversiblePattern(patternCompile, regexFilter.reversed));
                        } else {
                            arrayList.add(new HashablePattern(regexFilter.id, new ReversiblePattern(patternCompile, regexFilter.reversed)));
                        }
                    }
                }
                LongSparseArray<HashSet<HashablePattern>> longSparseArrayBuildExclusions = buildExclusions(allExclusions, arrayList);
                for (OSourceFilterCacheController osourceFilterCacheController : Instance) {
                    if (osourceFilterCacheController != null) {
                        osourceFilterCacheController.sharedPatterns = arrayList;
                        osourceFilterCacheController.patternsByDialogId = longSparseArray;
                        osourceFilterCacheController.exclusionsByDialogId = longSparseArrayBuildExclusions;
                        osourceFilterCacheController.filteredMessages = new ThreadSafeLongSparseArray<>();
                        osourceFilterCacheController.filteredGroups = new ThreadSafeLongSparseArray<>();
                    }
                }
                NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationNameOnUIThread(OSourceConstants.FILTERS_UPDATED, new Object[0]);
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public HashSet<HashablePattern> getExclusionsByDialogId(long j) {
        if (this.exclusionsByDialogId == null) {
            rebuildCache();
        }
        return this.exclusionsByDialogId.get(j);
    }

    public ArrayList<ReversiblePattern> getPatternsByDialogId(long j) {
        if (this.patternsByDialogId == null) {
            rebuildCache();
        }
        return this.patternsByDialogId.get(j);
    }

    public ArrayList<HashablePattern> getSharedPatterns() {
        if (this.sharedPatterns == null) {
            rebuildCache();
        }
        return this.sharedPatterns;
    }

    public void invalidate(MessageObject messageObject) {
        ConcurrentHashMap<Integer, Boolean> map = this.filteredMessages.get(messageObject.getDialogId());
        if (map != null) {
            map.remove(Integer.valueOf(messageObject.getId()));
        }
        ConcurrentHashMap<Long, Boolean> map2 = this.filteredGroups.get(messageObject.getDialogId());
        if (map2 != null) {
            map2.remove(Long.valueOf(messageObject.getGroupId()));
        }
    }

    public Boolean isFiltered(MessageObject messageObject, MessageObject.GroupedMessages groupedMessages) {
        Boolean boolIsFilteredSingle = isFilteredSingle(messageObject);
        return boolIsFilteredSingle != null ? boolIsFilteredSingle : isFilteredGroup(messageObject, groupedMessages);
    }

    public void putFiltered(MessageObject messageObject, MessageObject.GroupedMessages groupedMessages, boolean z) {
        ConcurrentHashMap<Integer, Boolean> map = this.filteredMessages.get(messageObject.getDialogId());
        if (map == null) {
            map = new ConcurrentHashMap<>();
            this.filteredMessages.put(messageObject.getDialogId(), map);
        }
        map.put(Integer.valueOf(messageObject.getId()), Boolean.valueOf(z));
        long groupId = groupedMessages == null ? messageObject.getGroupId() : groupedMessages.groupId;
        if (groupId == 0) {
            return;
        }
        ConcurrentHashMap<Long, Boolean> map2 = this.filteredGroups.get(messageObject.getDialogId());
        if (map2 == null) {
            map2 = new ConcurrentHashMap<>();
            this.filteredGroups.put(messageObject.getDialogId(), map2);
        }
        map2.put(Long.valueOf(groupId), Boolean.valueOf(z));
    }
}
