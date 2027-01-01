package com.kernel.osourcegram.utils.filters;

import java.util.ArrayList;
import java.util.Iterator;
import org.telegram.tlgen.*;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_iv;

public abstract class OSourceRichMessageTextExtractor {
    private static void appendBlock(StringBuilder sb, TL_iv.PageBlock pageBlock, int i) {
        if (pageBlock == null || i > 16) {
            return;
        }
        appendRichTextLine(sb, pageBlock.text, i);
        if (pageBlock instanceof TL_iv.pageBlockAuthorDate) {
            appendRichTextLine(sb, ((TL_iv.pageBlockAuthorDate) pageBlock).author, i);
        } else if (pageBlock instanceof TL_iv.pageBlockBlockquote) {
            appendRichTextLine(sb, ((TL_iv.pageBlockBlockquote) pageBlock).caption, i);
        } else if (pageBlock instanceof TL_iv.pageBlockBlockquoteBlocks) {
            TL_iv.pageBlockBlockquoteBlocks pageblockblockquoteblocks = (TL_iv.pageBlockBlockquoteBlocks) pageBlock;
            appendBlocks(sb, pageblockblockquoteblocks.blocks, i + 1);
            appendRichTextLine(sb, pageblockblockquoteblocks.caption, i);
        } else if (pageBlock instanceof TL_iv.pageBlockPullquote) {
            appendRichTextLine(sb, ((TL_iv.pageBlockPullquote) pageBlock).caption, i);
        } else if (pageBlock instanceof TL_iv.pageBlockCover) {
            appendBlock(sb, ((TL_iv.pageBlockCover) pageBlock).cover, i + 1);
        } else if (pageBlock instanceof TL_iv.pageBlockList) {
            appendList(sb, (TL_iv.pageBlockList) pageBlock, i + 1);
        } else if (pageBlock instanceof TL_iv.pageBlockOrderedList) {
            appendOrderedList(sb, (TL_iv.pageBlockOrderedList) pageBlock, i + 1);
        } else if (pageBlock instanceof TL_iv.pageBlockTable) {
            appendTable(sb, (TL_iv.pageBlockTable) pageBlock, i + 1);
        } else if (pageBlock instanceof TL_iv.pageBlockDetails) {
            TL_iv.pageBlockDetails pageblockdetails = (TL_iv.pageBlockDetails) pageBlock;
            appendRichTextLine(sb, pageblockdetails.title, i);
            appendBlocks(sb, pageblockdetails.blocks, i + 1);
        } else if (pageBlock instanceof TL_iv.pageBlockRelatedArticles) {
            appendRelatedArticles(sb, (TL_iv.pageBlockRelatedArticles) pageBlock, i);
        } else if (pageBlock instanceof TL_iv.pageBlockEmbedPost) {
            TL_iv.pageBlockEmbedPost pageblockembedpost = (TL_iv.pageBlockEmbedPost) pageBlock;
            appendLine(sb, pageblockembedpost.author);
            appendLine(sb, pageblockembedpost.url);
            appendBlocks(sb, pageblockembedpost.blocks, i + 1);
        } else if (pageBlock instanceof TL_iv.pageBlockEmbed) {
            appendLine(sb, ((TL_iv.pageBlockEmbed) pageBlock).url);
        } else if (pageBlock instanceof TL_iv.pageBlockPhoto) {
            appendLine(sb, ((TL_iv.pageBlockPhoto) pageBlock).url);
        } else if (pageBlock instanceof TL_iv.pageBlockCollage) {
            appendBlocks(sb, ((TL_iv.pageBlockCollage) pageBlock).items, i + 1);
        } else if (pageBlock instanceof TL_iv.pageBlockSlideshow) {
            appendBlocks(sb, ((TL_iv.pageBlockSlideshow) pageBlock).items, i + 1);
        } else if (pageBlock instanceof TL_iv.pageBlockChannel) {
            TL_iv.pageBlockChannel pageblockchannel = (TL_iv.pageBlockChannel) pageBlock;
            TLGen_Chat chat = pageblockchannel.channel;
            if (chat != null) {
                appendLine(sb, chat.title);
                appendLine(sb, pageblockchannel.channel.username);
            }
        } else if (pageBlock instanceof TL_iv.pageBlockMath) {
            appendLine(sb, ((TL_iv.pageBlockMath) pageBlock).source);
        }
        appendCaption(sb, pageBlock.caption, i);
    }

    private static void appendBlocks(StringBuilder sb, Iterable<TL_iv.PageBlock> iterable, int i) {
        if (iterable == null || i > 16) {
            return;
        }
        Iterator<TL_iv.PageBlock> it = iterable.iterator();
        while (it.hasNext()) {
            appendBlock(sb, it.next(), i);
        }
    }

    private static void appendCaption(StringBuilder sb, TLGen_PageCaption pageCaption, int i) {
        if (pageCaption == null) {
            return;
        }
        appendRichTextLine(sb, pageCaption.text, i);
        appendRichTextLine(sb, pageCaption.credit, i);
    }

    private static void appendDocumentMetadata(StringBuilder sb, TLGen_RichMessage richMessage) {
        ArrayList<TLRPC.DocumentAttribute> arrayList;
        ArrayList<TLRPC.Document> arrayList2 = richMessage.documents;
        if (arrayList2 == null) {
            return;
        }
        int size = arrayList2.size();
        int i = 0;
        while (i < size) {
            TLRPC.Document document = arrayList2.get(i);
            i++;
            TLRPC.Document document2 = document;
            if (document2 != null && (arrayList = document2.attributes) != null) {
                int size2 = arrayList.size();
                int i2 = 0;
                while (i2 < size2) {
                    TLRPC.DocumentAttribute documentAttribute = arrayList.get(i2);
                    i2++;
                    TLRPC.DocumentAttribute documentAttribute2 = documentAttribute;
                    if (documentAttribute2 instanceof TLRPC.TL_documentAttributeFilename) {
                        appendLine(sb, ((TLRPC.TL_documentAttributeFilename) documentAttribute2).file_name);
                    } else if (documentAttribute2 instanceof TLRPC.TL_documentAttributeAudio) {
                        TLRPC.TL_documentAttributeAudio tL_documentAttributeAudio = (TLRPC.TL_documentAttributeAudio) documentAttribute2;
                        appendLine(sb, tL_documentAttributeAudio.performer);
                        appendLine(sb, tL_documentAttributeAudio.title);
                    }
                }
            }
        }
    }

    private static void appendLine(StringBuilder sb, CharSequence charSequence) {
        if (charSequence == null || charSequence.length() == 0) {
            return;
        }
        if (sb.length() > 0 && sb.charAt(sb.length() - 1) != '\n') {
            sb.append('\n');
        }
        sb.append(charSequence);
        if (sb.charAt(sb.length() - 1) != '\n') {
            sb.append('\n');
        }
    }

    private static void appendList(StringBuilder sb, TL_iv.pageBlockList pageblocklist, int i) {
        ArrayList<TLGen_PageListItem> arrayList = pageblocklist.items;
        if (arrayList == null || i > 16) {
            return;
        }
        int size = arrayList.size();
        int i2 = 0;
        while (i2 < size) {
            TLGen_PageListItem pageListItem = arrayList.get(i2);
            i2++;
            TLGen_PageListItem pageListItem2 = pageListItem;
            if (pageListItem2 instanceof TLGen_PageListItem_pageListItemText) {
                appendRichTextLine(sb, ((TLGen_PageListItem_pageListItemText) pageListItem2).text, i);
            } else if (pageListItem2 instanceof TLGen_PageListItem_pageListItemBlocks) {
                appendBlocks(sb, ((TLGen_PageListItem_pageListItemBlocks) pageListItem2).blocks, i);
            }
        }
    }

    private static void appendOrderedList(StringBuilder sb, TL_iv.pageBlockOrderedList pageblockorderedlist, int i) {
        ArrayList<TLGen_PageListOrderedItem> arrayList = pageblockorderedlist.items;
        if (arrayList == null || i > 16) {
            return;
        }
        int size = arrayList.size();
        int i2 = 0;
        while (i2 < size) {
            TLGen_PageListOrderedItem pageListOrderedItem = arrayList.get(i2);
            i2++;
            TLGen_PageListOrderedItem pageListOrderedItem2 = pageListOrderedItem;
            if (pageListOrderedItem2 instanceof TLGen_PageListOrderedItem_pageListOrderedItemText) {
                TLGen_PageListOrderedItem_pageListOrderedItemText tL_pageListOrderedItemText = (TLGen_PageListOrderedItem_pageListOrderedItemText) pageListOrderedItem2;
                appendRichTextLine(sb, tL_pageListOrderedItemText.num, tL_pageListOrderedItemText.text, i);
            } else if (pageListOrderedItem2 instanceof TLGen_PageListOrderedItem_pageListOrderedItemBlocks) {
                TLGen_PageListOrderedItem_pageListOrderedItemBlocks tL_pageListOrderedItemBlocks = (TLGen_PageListOrderedItem_pageListOrderedItemBlocks) pageListOrderedItem2;
                appendLine(sb, tL_pageListOrderedItemBlocks.num);
                appendBlocks(sb, tL_pageListOrderedItemBlocks.blocks, i);
            }
        }
    }

    private static void appendRaw(StringBuilder sb, CharSequence charSequence) {
        if (charSequence == null || charSequence.length() <= 0) {
            return;
        }
        sb.append(charSequence);
    }

    private static void appendRelatedArticles(StringBuilder sb, TL_iv.pageBlockRelatedArticles pageblockrelatedarticles, int i) {
        appendRichTextLine(sb, pageblockrelatedarticles.title, i);
        ArrayList<TLGen_PageRelatedArticle> arrayList = pageblockrelatedarticles.articles;
        if (arrayList == null) {
            return;
        }
        int size = arrayList.size();
        int i2 = 0;
        while (i2 < size) {
            TLGen_PageRelatedArticle pagerelatedarticle = arrayList.get(i2);
            i2++;
            TLGen_PageRelatedArticle pagerelatedarticle2 = pagerelatedarticle;
            if (pagerelatedarticle2 != null) {
                appendLine(sb, pagerelatedarticle2.title);
                appendLine(sb, pagerelatedarticle2.description);
                appendLine(sb, pagerelatedarticle2.author);
                appendLine(sb, pagerelatedarticle2.url);
            }
        }
    }

    private static void appendRichText(StringBuilder sb, StringBuilder sb2, TL_iv.RichText richText, int i) {
        if (richText == null || i > 16) {
            return;
        }
        if (richText instanceof TL_iv.textPlain) {
            appendRaw(sb, ((TL_iv.textPlain) richText).text);
        } else if (richText instanceof TL_iv.textConcat) {
            ArrayList<TL_iv.RichText> arrayList = ((TL_iv.textConcat) richText).texts;
            if (arrayList != null) {
                int size = arrayList.size();
                int i2 = 0;
                while (i2 < size) {
                    TL_iv.RichText richText2 = arrayList.get(i2);
                    i2++;
                    appendRichText(sb, sb2, richText2, i + 1);
                }
            }
        } else if (richText instanceof TL_iv.textMath) {
            appendRaw(sb, ((TL_iv.textMath) richText).source);
        } else if (richText instanceof TL_iv.textCustomEmoji) {
            appendRaw(sb, ((TL_iv.textCustomEmoji) richText).alt);
        } else if (richText instanceof TL_iv.textDiff) {
            appendRichText(sb, sb2, ((TL_iv.textDiff) richText).text, i + 1);
        } else {
            appendRichText(sb, sb2, richText.text, i + 1);
        }
        if (richText instanceof TL_iv.textUrl) {
            appendLine(sb2, ((TL_iv.textUrl) richText).url);
        } else if (richText instanceof TL_iv.textEmail) {
            appendLine(sb2, ((TL_iv.textEmail) richText).email);
        } else if (richText instanceof TL_iv.textPhone) {
            appendLine(sb2, ((TL_iv.textPhone) richText).phone);
        }
    }

    private static void appendRichTextLine(StringBuilder sb, String str, TL_iv.RichText richText, int i) {
        if (richText == null || i > 16) {
            return;
        }
        StringBuilder sb2 = new StringBuilder();
        StringBuilder sb3 = new StringBuilder();
        appendRichText(sb2, sb3, richText, i);
        if (str != null && !str.isEmpty()) {
            if (!str.endsWith(".")) {
                str = str.concat(".");
            }
            sb2.insert(0, str.concat(" "));
        }
        appendLine(sb, sb2);
        appendLine(sb, sb3);
    }

    private static void appendRichTextLine(StringBuilder sb, TL_iv.RichText richText, int i) {
        appendRichTextLine(sb, null, richText, i);
    }

    private static void appendTable(StringBuilder sb, TL_iv.pageBlockTable pageblocktable, int i) {
        ArrayList<TLGen_PageTableCell> arrayList;
        appendRichTextLine(sb, pageblocktable.title, i);
        ArrayList<TLGen_PageTableRow> arrayList2 = pageblocktable.rows;
        if (arrayList2 == null || i > 16) {
            return;
        }
        int size = arrayList2.size();
        int i2 = 0;
        while (i2 < size) {
            TLGen_PageTableRow pagetablerow = arrayList2.get(i2);
            i2++;
            TLGen_PageTableRow pagetablerow2 = pagetablerow;
            if (pagetablerow2 != null && (arrayList = pagetablerow2.cells) != null) {
                int size2 = arrayList.size();
                int i3 = 0;
                while (i3 < size2) {
                    TLGen_PageTableCell pagetablecell = arrayList.get(i3);
                    i3++;
                    TLGen_PageTableCell pagetablecell2 = pagetablecell;
                    if (pagetablecell2 != null) {
                        appendRichTextLine(sb, pagetablecell2.text, i);
                    }
                }
            }
        }
    }

    public static String extract(TLGen_RichMessage richMessage) {
        if (richMessage == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        appendBlocks(sb, richMessage.blocks, 0);
        appendDocumentMetadata(sb, richMessage);
        return sb.toString();
    }
}
