package com.kernel.osourcegram.utils;

import org.telegram.tgnet.TLRPC;

public class OSourceFileLocation extends TLRPC.FileLocation {
    public String path;

    public OSourceFileLocation(String str) {
        this.path = str;
    }
}
