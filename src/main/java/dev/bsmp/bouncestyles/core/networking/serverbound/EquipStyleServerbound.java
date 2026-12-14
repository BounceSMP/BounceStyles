package dev.bsmp.bouncestyles.core.networking.serverbound;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.bsmp.bouncestyles.core.BounceStylesRegistries;
import dev.bsmp.bouncestyles.api.style.Category;
import dev.bsmp.bouncestyles.core.BounceStyles;
import dev.bsmp.bouncestyles.api.data.EquippedStyle;
import dev.bsmp.bouncestyles.core.networking.StylePacket;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;

import java.util.Map;

public record EquipStyleServerbound(int entityId, Map<Category, EquippedStyle> styleMap) implements StylePacket.ServerboundStylePacket {
    public EquipStyleServerbound(int entityId, Category category) {
        this(entityId, Map.of(category, new EquippedStyle()));
    }

    public EquipStyleServerbound(int entityId, Category category, Identifier styleId) {
        this(entityId, category, styleId, -1);
    }

    public EquipStyleServerbound(int entityId, Category category, Identifier styleId, int textureId) {
        this(entityId, Map.of(category, new EquippedStyle(BounceStylesRegistries.getStyle(styleId).orElse(null), textureId)));
    }

    //? if <= 1.20.1 {
    /*private static final Codec<Map<Category, Optional<Pair<Identifier, Integer>>>> CODEC = Codec.unboundedMap(Category.CODEC, Codec.optionalField("value", Codec.pair(
            Identifier.CODEC.fieldOf("style_id").codec(),
            Codec.INT.optionalFieldOf("texture_variant", -1).codec()
    )).codec());
    *///?} elif >= 1.21.1 {
    public static final Type<EquipStyleServerbound> TYPE = new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(BounceStyles.id("serverbound_equip_style"));

    @Override
    public Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }

    public static final net.minecraft.network.codec.StreamCodec<ByteBuf, EquipStyleServerbound> STREAM_CODEC = net.minecraft.network.codec.StreamCodec.composite(
            net.minecraft.network.codec.ByteBufCodecs.fromCodec(Codec.INT),
            EquipStyleServerbound::entityId,
            net.minecraft.network.codec.ByteBufCodecs.fromCodec(Codec.unboundedMap(Category.CODEC, EquippedStyle.CODEC)),
            EquipStyleServerbound::styleMap,
            EquipStyleServerbound::new
    );
    //?}
}
