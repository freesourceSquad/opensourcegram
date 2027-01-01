package com.kernel.osourcegram.utils;

import com.kernel.osourcegram.controllers.OSourceMapper;
import com.kernel.osourcegram.utils.seq.OSourceSequentialUtils;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import org.telegram.tlgen.*;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.DialogObject;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.NativeByteBuffer;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_iv;

public abstract class OSourceRichForward {
    public static boolean canForward(int i, MessageObject messageObject, long j) {
        TLGen_RichMessage richMessage;
        if (messageObject == null || messageObject.messageOwner == null || DialogObject.isEncryptedDialog(j) || (richMessage = messageObject.messageOwner.rich_message) == null || richMessage.blocks.isEmpty()) {
            return false;
        }
        return MessagesController.getInstance(i).richEditorAllowed();
    }

    private static TLGen_RichMessage clone(TLGen_RichMessage richMessage) {
        byte[] bArrSerializeSingle = OSourceMapper.serializeSingle(richMessage);
        if (bArrSerializeSingle == null || bArrSerializeSingle.length == 0) {
            return null;
        }
        return (TLGen_RichMessage) OSourceMapper.deserializeSingle(bArrSerializeSingle, new Function() {
            @Override
            public final Object apply(Object obj) {
                NativeByteBuffer nativeByteBuffer = (NativeByteBuffer) obj;
                return TLGen_RichMessage.TLdeserialize(nativeByteBuffer, nativeByteBuffer.readInt32(false), false);
            }
        });
    }

    private static File getExistingFile(int i, TLObject tLObject) {
        if (tLObject == null) {
            return null;
        }
        FileLoader fileLoader = FileLoader.getInstance(i);
        File pathToAttach = fileLoader.getPathToAttach(tLObject, false);
        if (pathToAttach != null && pathToAttach.exists() && pathToAttach.length() > 0) {
            return pathToAttach;
        }
        File pathToAttach2 = fileLoader.getPathToAttach(tLObject, true);
        if (pathToAttach2 == null || !pathToAttach2.exists() || pathToAttach2.length() <= 0) {
            return null;
        }
        return pathToAttach2;
    }

    private static TLRPC.PhotoSize getPhotoSize(TLRPC.Photo photo) {
        return FileLoader.getClosestPhotoSizeWithSize(photo.sizes, AndroidUtilities.getPhotoSize(true));
    }

    public static TLGen_RichMessage prepare(int i, MessageObject messageObject, ArrayList<TLGen_InputUser> arrayList) {
        TLGen_RichMessage richMessageClone = clone(messageObject.messageOwner.rich_message);
        if (richMessageClone == null) {
            OSourceLog.w("failed to clone rich message " + messageObject.getId());
            return null;
        }
        ArrayList arrayList2 = new ArrayList();
        ArrayList<TLRPC.Photo> arrayList3 = richMessageClone.photos;
        int size = arrayList3.size();
        int i2 = 0;
        int i3 = 0;
        while (i3 < size) {
            TLRPC.Photo photo = arrayList3.get(i3);
            i3++;
            TLRPC.Photo photo2 = photo;
            if (getExistingFile(i, getPhotoSize(photo2)) == null) {
                arrayList2.add(photo2);
            }
        }
        ArrayList<TLRPC.Document> arrayList4 = richMessageClone.documents;
        int size2 = arrayList4.size();
        int i4 = 0;
        while (i4 < size2) {
            TLRPC.Document document = arrayList4.get(i4);
            i4++;
            TLRPC.Document document2 = document;
            if (getExistingFile(i, document2) == null) {
                arrayList2.add(document2);
            }
        }
        OSourceSequentialUtils.loadMediaSync(i, messageObject, arrayList2);
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        ArrayList<TLRPC.Photo> arrayList5 = richMessageClone.photos;
        int size3 = arrayList5.size();
        int i5 = 0;
        while (i5 < size3) {
            TLRPC.Photo photo3 = arrayList5.get(i5);
            i5++;
            TLRPC.Photo photo4 = photo3;
            TLRPC.Photo photoUpload = upload(i, photo4);
            if (photoUpload != null) {
                linkedHashMap.put(Long.valueOf(photo4.id), photoUpload);
            }
        }
        LinkedHashMap linkedHashMap2 = new LinkedHashMap();
        ArrayList<TLRPC.Document> arrayList6 = richMessageClone.documents;
        int size4 = arrayList6.size();
        int i6 = 0;
        while (i6 < size4) {
            TLRPC.Document document3 = arrayList6.get(i6);
            i6++;
            TLRPC.Document document4 = document3;
            TLRPC.Document documentUpload = upload(i, document4);
            if (documentUpload != null) {
                linkedHashMap2.put(Long.valueOf(document4.id), documentUpload);
            }
        }
        ArrayList<TL_iv.PageBlock> arrayListRemap = remap(richMessageClone.blocks, linkedHashMap, linkedHashMap2, 0);
        if (arrayListRemap.isEmpty()) {
            return null;
        }
        richMessageClone.blocks = arrayListRemap;
        richMessageClone.photos = new ArrayList<>(linkedHashMap.values());
        richMessageClone.documents = new ArrayList<>(linkedHashMap2.values());
        IdentityHashMap identityHashMap = new IdentityHashMap();
        ArrayList<TL_iv.PageBlock> arrayList7 = richMessageClone.blocks;
        int size5 = arrayList7.size();
        while (i2 < size5) {
            TL_iv.PageBlock pageBlock = arrayList7.get(i2);
            i2++;
            sanitizeObject(i, pageBlock, arrayList, identityHashMap);
        }
        return richMessageClone;
    }

    private static ArrayList<TL_iv.PageBlock> remap(ArrayList<TL_iv.PageBlock> arrayList, Map<Long, TLRPC.Photo> map, Map<Long, TLRPC.Document> map2, int i) {
        ArrayList<TL_iv.PageBlock> arrayList2 = new ArrayList<>(arrayList.size());
        if (i <= 16) {
            int size = arrayList.size();
            int i2 = 0;
            while (i2 < size) {
                TL_iv.PageBlock pageBlock = arrayList.get(i2);
                i2++;
                TL_iv.PageBlock pageBlock2 = pageBlock;
                if (remapBlock(pageBlock2, map, map2, i)) {
                    arrayList2.add(pageBlock2);
                }
            }
        }
        return arrayList2;
    }

    private static boolean remapBlock(TL_iv.PageBlock pageBlock, Map<Long, TLRPC.Photo> map, Map<Long, TLRPC.Document> map2, int i) {
        int i2 = 0;
        if (pageBlock == null || i > 16) {
            return false;
        }
        if (pageBlock instanceof TL_iv.pageBlockPhoto) {
            TL_iv.pageBlockPhoto pageblockphoto = (TL_iv.pageBlockPhoto) pageBlock;
            TLRPC.Photo photo = map.get(Long.valueOf(pageblockphoto.photo_id));
            if (photo == null) {
                return false;
            }
            pageblockphoto.photo_id = photo.id;
            pageblockphoto.webpage_id = 0L;
        } else if (pageBlock instanceof TL_iv.pageBlockVideo) {
            TL_iv.pageBlockVideo pageblockvideo = (TL_iv.pageBlockVideo) pageBlock;
            TLRPC.Document document = map2.get(Long.valueOf(pageblockvideo.video_id));
            if (document == null) {
                return false;
            }
            pageblockvideo.video_id = document.id;
        } else if (pageBlock instanceof TL_iv.pageBlockAudio) {
            TL_iv.pageBlockAudio pageblockaudio = (TL_iv.pageBlockAudio) pageBlock;
            TLRPC.Document document2 = map2.get(Long.valueOf(pageblockaudio.audio_id));
            if (document2 == null) {
                return false;
            }
            pageblockaudio.audio_id = document2.id;
        } else if (pageBlock instanceof TL_iv.pageBlockEmbedPost) {
            TL_iv.pageBlockEmbedPost pageblockembedpost = (TL_iv.pageBlockEmbedPost) pageBlock;
            TLRPC.Photo photo2 = map.get(Long.valueOf(pageblockembedpost.author_photo_id));
            pageblockembedpost.author_photo_id = photo2 == null ? 0L : photo2.id;
            pageblockembedpost.webpage_id = 0L;
            pageblockembedpost.blocks = remap(pageblockembedpost.blocks, map, map2, i + 1);
        } else if (pageBlock instanceof TL_iv.pageBlockEmbed) {
            TL_iv.pageBlockEmbed pageblockembed = (TL_iv.pageBlockEmbed) pageBlock;
            if (TLObject.hasFlag(pageblockembed.flags, 16)) {
                TLRPC.Photo photo3 = map.get(Long.valueOf(pageblockembed.poster_photo_id));
                if (photo3 != null) {
                    pageblockembed.poster_photo_id = photo3.id;
                } else {
                    pageblockembed.poster_photo_id = 0L;
                    pageblockembed.flags = TLObject.setFlag(pageblockembed.flags, 16, false);
                }
            }
        } else if (pageBlock instanceof TL_iv.pageBlockRelatedArticles) {
            ArrayList<TLGen_PageRelatedArticle> arrayList = ((TL_iv.pageBlockRelatedArticles) pageBlock).articles;
            int size = arrayList.size();
            int i3 = 0;
            while (i3 < size) {
                TLGen_PageRelatedArticle pagerelatedarticle = arrayList.get(i3);
                i3++;
                TLGen_PageRelatedArticle pagerelatedarticle2 = pagerelatedarticle;
                pagerelatedarticle2.webpage_id = 0L;
                if (TLObject.hasFlag(pagerelatedarticle2.flags, 4)) {
                    TLRPC.Photo photo4 = map.get(Long.valueOf(pagerelatedarticle2.photo_id));
                    if (photo4 != null) {
                        pagerelatedarticle2.photo_id = photo4.id;
                    } else {
                        pagerelatedarticle2.photo_id = 0L;
                        pagerelatedarticle2.flags = TLObject.setFlag(pagerelatedarticle2.flags, 4, false);
                    }
                }
            }
        } else {
            if (pageBlock instanceof TL_iv.pageBlockCover) {
                return remapBlock(((TL_iv.pageBlockCover) pageBlock).cover, map, map2, i + 1);
            }
            if (pageBlock instanceof TL_iv.pageBlockCollage) {
                TL_iv.pageBlockCollage pageblockcollage = (TL_iv.pageBlockCollage) pageBlock;
                ArrayList<TL_iv.PageBlock> arrayListRemap = remap(pageblockcollage.items, map, map2, i + 1);
                pageblockcollage.items = arrayListRemap;
                return !arrayListRemap.isEmpty();
            }
            if (pageBlock instanceof TL_iv.pageBlockSlideshow) {
                TL_iv.pageBlockSlideshow pageblockslideshow = (TL_iv.pageBlockSlideshow) pageBlock;
                ArrayList<TL_iv.PageBlock> arrayListRemap2 = remap(pageblockslideshow.items, map, map2, i + 1);
                pageblockslideshow.items = arrayListRemap2;
                return !arrayListRemap2.isEmpty();
            }
            if (pageBlock instanceof TL_iv.pageBlockDetails) {
                TL_iv.pageBlockDetails pageblockdetails = (TL_iv.pageBlockDetails) pageBlock;
                pageblockdetails.blocks = remap(pageblockdetails.blocks, map, map2, i + 1);
            } else if (pageBlock instanceof TL_iv.pageBlockBlockquoteBlocks) {
                TL_iv.pageBlockBlockquoteBlocks pageblockblockquoteblocks = (TL_iv.pageBlockBlockquoteBlocks) pageBlock;
                pageblockblockquoteblocks.blocks = remap(pageblockblockquoteblocks.blocks, map, map2, i + 1);
            } else if (pageBlock instanceof TL_iv.pageBlockList) {
                ArrayList<TLGen_PageListItem> arrayList2 = ((TL_iv.pageBlockList) pageBlock).items;
                int size2 = arrayList2.size();
                while (i2 < size2) {
                    TLGen_PageListItem pageListItem = arrayList2.get(i2);
                    i2++;
                    TLGen_PageListItem pageListItem2 = pageListItem;
                    if (pageListItem2 instanceof TLGen_PageListItem_pageListItemBlocks) {
                        TLGen_PageListItem_pageListItemBlocks tL_pageListItemBlocks = (TLGen_PageListItem_pageListItemBlocks) pageListItem2;
                        tL_pageListItemBlocks.blocks = remap(tL_pageListItemBlocks.blocks, map, map2, i + 1);
                    }
                }
            } else if (pageBlock instanceof TL_iv.pageBlockOrderedList) {
                ArrayList<TLGen_PageListOrderedItem> arrayList3 = ((TL_iv.pageBlockOrderedList) pageBlock).items;
                int size3 = arrayList3.size();
                while (i2 < size3) {
                    TLGen_PageListOrderedItem pageListOrderedItem = arrayList3.get(i2);
                    i2++;
                    TLGen_PageListOrderedItem pageListOrderedItem2 = pageListOrderedItem;
                    if (pageListOrderedItem2 instanceof TLGen_PageListOrderedItem_pageListOrderedItemBlocks) {
                        TLGen_PageListOrderedItem_pageListOrderedItemBlocks tL_pageListOrderedItemBlocks = (TLGen_PageListOrderedItem_pageListOrderedItemBlocks) pageListOrderedItem2;
                        tL_pageListOrderedItemBlocks.blocks = remap(tL_pageListOrderedItemBlocks.blocks, map, map2, i + 1);
                    }
                }
            }
        }
        return true;
    }

    /** A part of a page: nested in TL_iv or generated from the scheme (rows, cells, list items). */
    private static boolean isPageObject(Object object) {
        return object instanceof TLObject && (object.getClass().getEnclosingClass() == TL_iv.class || object.getClass().getSimpleName().startsWith("TLGen_Page"));
    }

    private static void sanitizeObject(int i, Object obj, ArrayList<TLGen_InputUser> arrayList, IdentityHashMap<Object, Boolean> identityHashMap) {
        if (obj == null || identityHashMap.put(obj, Boolean.TRUE) != null) {
            return;
        }
        for (Field field : obj.getClass().getFields()) {
            if (!Modifier.isStatic(field.getModifiers())) {
                try {
                    Object obj2 = field.get(obj);
                    if (obj2 instanceof TL_iv.RichText) {
                        field.set(obj, sanitizeText(i, (TL_iv.RichText) obj2, arrayList));
                    } else if (obj2 instanceof List) {
                        List list = (List) obj2;
                        for (int i2 = 0; i2 < list.size(); i2++) {
                            Object obj3 = list.get(i2);
                            if (obj3 instanceof TL_iv.RichText) {
                                list.set(i2, sanitizeText(i, (TL_iv.RichText) obj3, arrayList));
                            } else if (isPageObject(obj3)) {
                                sanitizeObject(i, obj3, arrayList, identityHashMap);
                            }
                        }
                    } else if (isPageObject(obj2)) {
                        sanitizeObject(i, obj2, arrayList, identityHashMap);
                    }
                } catch (IllegalAccessException unused) {
                }
            }
        }
    }

    private static TL_iv.RichText sanitizeText(int i, TL_iv.RichText richText, ArrayList<TLGen_InputUser> arrayList) {
        TLGen_InputUser inputUser;
        if (richText == null) {
            return null;
        }
        if (richText instanceof TL_iv.textImage) {
            return new TL_iv.textEmpty();
        }
        if ((richText instanceof TL_iv.textPhone) || (richText instanceof TL_iv.textEmail) || (richText instanceof TL_iv.textAnchor) || (richText instanceof TL_iv.textMention) || (richText instanceof TL_iv.textHashtag) || (richText instanceof TL_iv.textBotCommand) || (richText instanceof TL_iv.textCashtag) || (richText instanceof TL_iv.textAutoUrl) || (richText instanceof TL_iv.textAutoEmail) || (richText instanceof TL_iv.textAutoPhone) || (richText instanceof TL_iv.textBankCard)) {
            TL_iv.RichText richText2 = richText.text;
            return richText2 == null ? new TL_iv.textEmpty() : sanitizeText(i, richText2, arrayList);
        }
        if (richText instanceof TL_iv.textDiff) {
            TL_iv.RichText richText3 = ((TL_iv.textDiff) richText).text;
            return richText3 == null ? new TL_iv.textEmpty() : sanitizeText(i, richText3, arrayList);
        }
        if (richText instanceof TL_iv.textMentionName) {
            TL_iv.textMentionName textmentionname = (TL_iv.textMentionName) richText;
            TLGen_InputUser inputUser2 = MessagesController.getInstance(i).getInputUser(textmentionname.user_id);
            if (inputUser2 instanceof TLGen_InputUser_inputUserEmpty) {
                TL_iv.RichText richText4 = textmentionname.text;
                return richText4 == null ? new TL_iv.textEmpty() : sanitizeText(i, richText4, arrayList);
            }
            inputUser2.user_id = textmentionname.user_id;
            int size = arrayList.size();
            int i2 = 0;
            do {
                if (i2 >= size) {
                    arrayList.add(inputUser2);
                    break;
                }
                inputUser = arrayList.get(i2);
                i2++;
            } while (inputUser.user_id != textmentionname.user_id);
        }
        if (richText instanceof TL_iv.textUrl) {
            richText.webpage_id = 0L;
        }
        TL_iv.RichText richText5 = richText.text;
        if (richText5 != null) {
            richText.text = sanitizeText(i, richText5, arrayList);
        }
        for (int i3 = 0; i3 < richText.texts.size(); i3++) {
            ArrayList<TL_iv.RichText> arrayList2 = richText.texts;
            arrayList2.set(i3, sanitizeText(i, arrayList2.get(i3), arrayList));
        }
        return richText;
    }

    private static TLRPC.Document upload(int i, TLRPC.Document document) {
        int i2;
        File existingFile = getExistingFile(i, document);
        if (existingFile == null) {
            OSourceLog.w("no local file for rich message document " + document.id);
            return null;
        }
        if (MessageObject.isVideoDocument(document)) {
            i2 = 33554432;
        } else {
            i2 = (MessageObject.isMusicDocument(document) || MessageObject.isVoiceDocument(document)) ? ConnectionsManager.FileTypeAudio : 67108864;
        }
        TLGen_InputFile inputFileUploadFileSync = OSourceSequentialUtils.uploadFileSync(i, existingFile.getAbsolutePath(), false, i2);
        if (inputFileUploadFileSync == null) {
            return null;
        }
        TLRPC.TL_inputMediaUploadedDocument tL_inputMediaUploadedDocument = new TLRPC.TL_inputMediaUploadedDocument();
        tL_inputMediaUploadedDocument.file = inputFileUploadFileSync;
        tL_inputMediaUploadedDocument.mime_type = document.mime_type;
        tL_inputMediaUploadedDocument.attributes.addAll(document.attributes);
        TLRPC.MessageMedia messageMediaUploadMediaSync = OSourceSequentialUtils.uploadMediaSync(i, tL_inputMediaUploadedDocument);
        if (messageMediaUploadMediaSync instanceof TLRPC.TL_messageMediaDocument) {
            return messageMediaUploadMediaSync.document;
        }
        return null;
    }

    private static TLRPC.Photo upload(int i, TLRPC.Photo photo) {
        File existingFile = getExistingFile(i, getPhotoSize(photo));
        if (existingFile == null) {
            OSourceLog.w("no local file for rich message photo " + photo.id);
            return null;
        }
        TLGen_InputFile inputFileUploadFileSync = OSourceSequentialUtils.uploadFileSync(i, existingFile.getAbsolutePath(), true, 16777216);
        if (inputFileUploadFileSync == null) {
            return null;
        }
        TLRPC.TL_inputMediaUploadedPhoto tL_inputMediaUploadedPhoto = new TLRPC.TL_inputMediaUploadedPhoto();
        tL_inputMediaUploadedPhoto.file = inputFileUploadFileSync;
        TLRPC.MessageMedia messageMediaUploadMediaSync = OSourceSequentialUtils.uploadMediaSync(i, tL_inputMediaUploadedPhoto);
        if (messageMediaUploadMediaSync instanceof TLRPC.TL_messageMediaPhoto) {
            return messageMediaUploadMediaSync.photo;
        }
        return null;
    }
}
