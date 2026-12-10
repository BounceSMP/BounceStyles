package dev.bsmp.bouncestyles.core.networking.serverbound;

import com.mojang.serialization.Codec;
import dev.bsmp.bouncestyles.core.BounceStyles;
import dev.bsmp.bouncestyles.core.networking.StylePacket;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.FriendlyByteBuf;

public record OpenStyleScreenServerbound(int targetEntityId) implements StylePacket.ServerboundStylePacket {
    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(targetEntityId);
    }

    public static OpenStyleScreenServerbound decode(FriendlyByteBuf buf) {
        return new OpenStyleScreenServerbound(buf.readInt());
    }

    //? if >= 1.21.1 {
    public static final Type<OpenStyleScreenServerbound> TYPE = new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(BounceStyles.id("serverbound_open_wardrobe"));

    public static final net.minecraft.network.codec.StreamCodec<ByteBuf, OpenStyleScreenServerbound> STREAM_CODEC = net.minecraft.network.codec.StreamCodec.composite(
            net.minecraft.network.codec.ByteBufCodecs.fromCodec(Codec.INT),
            OpenStyleScreenServerbound::targetEntityId,
            OpenStyleScreenServerbound::new
    );

    @Override
    public Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    //?}
}
