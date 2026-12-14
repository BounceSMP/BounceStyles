//? if fabric {
//~ avatar
package dev.bsmp.bouncestyles.compat.fabric.flashback;

import com.moulberry.flashback.action.Action;
import com.moulberry.flashback.playback.ReplayServer;
import dev.bsmp.bouncestyles.api.data.StyleData;
import dev.bsmp.bouncestyles.core.BounceStyles;
import dev.bsmp.bouncestyles.mixin.compat.flashback.ReplayServerAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Avatar;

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

        var entityId = byteBuf.readVarInt();
        //~ if >1.21.5 'readJsonWithCodec' -> 'readLenientJsonWithCodec'
        var styleData = byteBuf.readLenientJsonWithCodec(StyleData.CODEC);

        var entity = level.getEntity(entityId);
        if (entity instanceof Avatar avatar)
            StyleData.setEntityData(avatar, styleData);
    }

    public static void writeToBuffer(RegistryFriendlyByteBuf byteBuf, int avatarId, StyleData styleData) {
        byteBuf.writeResourceKey(Minecraft.getInstance().level.dimension());
        byteBuf.writeVarInt(avatarId);
        byteBuf.writeJsonWithCodec(StyleData.CODEC, styleData);
    }
}
//? }