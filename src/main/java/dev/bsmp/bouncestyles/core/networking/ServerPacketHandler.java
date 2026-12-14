//~ avatar
package dev.bsmp.bouncestyles.core.networking;

import dev.architectury.networking.NetworkManager;
import dev.bsmp.bouncestyles.api.data.StyleData;
import dev.bsmp.bouncestyles.core.BounceStyles;
import dev.bsmp.bouncestyles.core.data.preset.ServerPresets;
import dev.bsmp.bouncestyles.core.data.unlocks.UnlockManager;
import dev.bsmp.bouncestyles.core.networking.clientbound.OpenWardrobeUIClientbound;
import dev.bsmp.bouncestyles.core.networking.clientbound.SyncPresetsClientbound;
import dev.bsmp.bouncestyles.core.networking.clientbound.SyncStyleDataClientbound;
import dev.bsmp.bouncestyles.core.networking.serverbound.UpdatePresetServerbound;
import dev.bsmp.bouncestyles.core.networking.serverbound.EquipStyleServerbound;
import dev.bsmp.bouncestyles.core.networking.serverbound.OpenStyleScreenServerbound;
import dev.bsmp.bouncestyles.core.networking.serverbound.RequestPresetsServerbound;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Avatar;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class ServerPacketHandler {
    public static void handleEquipStyle(NetworkManager.PacketContext context, EquipStyleServerbound packet) {
        var entity = context.getPlayer().level().getEntity(packet.entityId());
        if (entity instanceof Avatar avatar) {
            StyleData styleData = StyleData.getEntityData(avatar);

            packet.styleMap().forEach((category, equippedStyle) -> {
                if (equippedStyle.getStyleId().isEmpty() || (!UnlockManager.requiresUnlocks(avatar) || UnlockManager.hasUnlocked(avatar, equippedStyle.getStyleId().get())))
                    styleData.equipStyle(category, equippedStyle);
            });

            new SyncStyleDataClientbound(avatar.getId(), styleData).sendToTrackingPlayers(avatar);
        }
        else {
            BounceStyles.LOGGER.warn("Tried to equip styles to an invalid entity");
        }
    }

    public static void handleOpenStyleScreen(NetworkManager.PacketContext context, OpenStyleScreenServerbound packet) {
        var sender = (ServerPlayer) context.getPlayer();
        var entity = sender.level().getEntity(packet.targetEntityId());

        //~ if >= 1.21.5 'Player' -> 'Avatar'
        if (entity instanceof Avatar target) {
            if (target == sender) {
                var unlocks = UnlockManager.requiresUnlocks(sender) ? UnlockManager.readUnlockData(sender).orElse(Set.of()).stream().toList() : null;
                new OpenWardrobeUIClientbound(packet.targetEntityId(), Optional.ofNullable(unlocks)).sendToPlayer(sender);
            }
            else {
                if (sender.isCreative() || UnlockManager.hasPermission(sender))
                    new OpenWardrobeUIClientbound(packet.targetEntityId(), Optional.empty()).sendToPlayer(sender);
                else
                    BounceStyles.LOGGER.warn("Avatar '{}' requested to edit Styles for another entity, but lacks permission.", sender.getDisplayName().getString());
            }
        }
    }

    public static void handleRequestPresets(NetworkManager.PacketContext context, RequestPresetsServerbound packet) {
        var player = (ServerPlayer) context.getPlayer();
        var server = player.level().getServer();
        new SyncPresetsClientbound(
                ServerPresets.getGlobalPresets(server).orElse(Map.of()),
                ServerPresets.getPlayerPresets(player).orElse(Map.of())
        ).sendToPlayer(player);
    }

    public static void handleCreatePreset(NetworkManager.PacketContext context, UpdatePresetServerbound packet) {
        var player = (ServerPlayer) context.getPlayer();
        ServerPresets.createPlayerPreset(player, packet.presetName(), packet.preset().orElse(null));
    }
}
