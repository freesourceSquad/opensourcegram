package com.kernel.osourcegram.utils.network;

import org.telegram.tgnet.InputSerializedData;
import org.telegram.tgnet.TLMethod;
import org.telegram.tgnet.TLObject;

/** A request that ghost mode does not change or drop. */
public class TLRPCWrappedBypass extends TLMethod<TLObject> {
    private final TLMethod<?> wrappedObject;

    private TLRPCWrappedBypass(TLMethod<?> object) {
        this.wrappedObject = object;
    }

    public static TLRPCWrappedBypass wrap(TLMethod<?> object) {
        return new TLRPCWrappedBypass(object);
    }

    public TLMethod<?> getWrappedObject() {
        return this.wrappedObject;
    }

    @Override
    public String getName() {
        return wrappedObject.getName();
    }

    @Override
    public TLObject deserializeResponseT(InputSerializedData stream, int constructor, boolean exception) {
        return wrappedObject.deserializeResponseT(stream, constructor, exception);
    }
}
