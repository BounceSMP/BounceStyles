package dev.bsmp.bouncestyles.core.networking;
//~ avatar

import dev.architectury.networking.NetworkManager;
import dev.bsmp.bouncestyles.compat.ClientCompatManager;
import dev.bsmp.bouncestyles.core.client.screen.WardrobeScreen;
import dev.bsmp.bouncestyles.api.data.StyleData;
import dev.bsmp.bouncestyles.core.data.preset.ClientPresets;
import dev.bsmp.bouncestyles.core.networking.clientbound.OpenWardrobeUIClientbound;
import dev.bsmp.bouncestyles.core.networking.clientbound.SyncPresetsClientbound;
import dev.bsmp.bouncestyles.core.networking.clientbound.SyncStyleDataClientbound;
import dev.bsmp.bouncestyles.core.networking.serverbound.RequestPresetsServerbound;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Entity;

//? if fabric
import dev.bsmp.bouncestyles.compat.fabric.flashback.FlashbackCompat;

public class ClientPacketHandler {
    public static void handleSyncStyleData(NetworkManager.PacketContext context, SyncStyleDataClientbound packet) {
        Entity entity = Minecraft.getInstance().player.level().getEntity(packet.entityId());

        if(entity instanceof Avatar avatar) {
            StyleData.setEntityData(avatar, packet.styleData());

            //? if fabric {
            if (ClientCompatManager.isFlashbackRecording())
                FlashbackCompat.recordStyleUpdate(avatar, packet.styleData());
            //? }
        }
    }

    public static void handleOpenWardrobeUI(NetworkManager.PacketContext context, OpenWardrobeUIClientbound packet) {
        var targetEntity = context.getPlayer().level().getEntity(packet.targetEntityId());

        if (targetEntity instanceof Avatar avatar) {
            new RequestPresetsServerbound().sendToServer();
            Minecraft.getInstance().setScreen(new WardrobeScreen(avatar, packet.unlocks().orElse(null)));
        }
    }

    public static void handleSyncPresets(NetworkManager.PacketContext context, SyncPresetsClientbound packet) {
        ClientPresets.loadPresets(packet.globalPresets(), packet.playerPresets());
        if (Minecraft.getInstance().screen instanceof WardrobeScreen screen)
            screen.refreshPresets();
    }
}
