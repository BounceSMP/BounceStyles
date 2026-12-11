//? if fabric {
package dev.bsmp.bouncestyles.compat.flashback;

import com.moulberry.flashback.action.Action;
import com.moulberry.flashback.playback.ReplayServer;
import dev.bsmp.bouncestyles.api.data.StyleData;
import dev.bsmp.bouncestyles.core.BounceStyles;
import dev.bsmp.bouncestyles.mixin.compat.flashback.ReplayServerAccessor;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Entity;

import java.util.HashMap;
import java.util.Map;

public class ActionBounceStyles implements Action {
    public static final ActionBounceStyles INSTANCE = new ActionBounceStyles();

    private ActionBounceStyles() {}

    @Override
    public Identifier name() {
        return BounceStyles.id("action/style_data");
    }

    @Override
    public void handle(ReplayServer replayServer, RegistryFriendlyByteBuf byteBuf) {
        ((ReplayServerAccessor) replayServer).getGamePacketHandler().flushPendingEntities();

        var dimension = byteBuf.readResourceKey(Registries.DIMENSION);
        var level = replayServer.getLevel(dimension);

        var size = byteBuf.readVarInt();

        for (int i = 0; i < size; i++) {
            var entityId = byteBuf.readVarInt();
            var styleData = byteBuf.readLenientJsonWithCodec(StyleData.CODEC);

            var entity = level.getEntity(entityId);
            if (entity instanceof Avatar avatar) {
                StyleData.setEntityData(avatar, styleData);
            }
        }
    }

    public static void writeToBuffer(RegistryFriendlyByteBuf byteBuf, Int2ObjectOpenHashMap<StyleData> dataMap) {
        byteBuf.writeResourceKey(Minecraft.getInstance().level.dimension());
        byteBuf.writeVarInt(dataMap.size());

        dataMap.forEach((id, styleData) -> {
            byteBuf.writeVarInt(id);
            byteBuf.writeJsonWithCodec(StyleData.CODEC, styleData);
        });
    }
}
//? }