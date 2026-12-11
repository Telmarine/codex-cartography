package com.tac5studios.codexcartography.compat;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Payload registration that changed shape between Minecraft versions. This copy is for 1.21.9 and up, where a
 * two-way channel takes its client handler separately (the single handler only covers the server side).
 */
public final class Payloads {

    private Payloads() {}

    /** A channel that goes both ways, handled here only when it arrives on the client. */
    public static <T extends CustomPacketPayload> void bothWaysClientHandled(PayloadRegistrar r, CustomPacketPayload.Type<T> type,
                                                                             StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                                                                             IPayloadHandler<T> clientHandler) {
        r.playBidirectional(type, codec, (p, ctx) -> { }, clientHandler);
    }
}
