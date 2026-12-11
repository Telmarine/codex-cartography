package com.tac5studios.codexcartography.compat;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Payload registration that changed shape between Minecraft versions. This copy is for 1.21.6 - 1.21.8: from 1.21.7
 * on, a two-way channel takes its client handler separately (the single handler only covers the server side).
 */
public final class Payloads {

    private static final boolean SPLIT_HANDLERS = splitHandlers();

    private Payloads() {}

    private static boolean splitHandlers() {
        try {
            PayloadRegistrar.class.getMethod("playBidirectional", CustomPacketPayload.Type.class, StreamCodec.class,
                    IPayloadHandler.class, IPayloadHandler.class);
            return true;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }

    /** A channel that goes both ways, handled here only when it arrives on the client. */
    public static <T extends CustomPacketPayload> void bothWaysClientHandled(PayloadRegistrar r, CustomPacketPayload.Type<T> type,
                                                                             StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                                                                             IPayloadHandler<T> clientHandler) {
        if (SPLIT_HANDLERS) r.playBidirectional(type, codec, (p, ctx) -> { }, clientHandler);
        else r.playBidirectional(type, codec, clientHandler);
    }
}
