package dev.bsmp.bouncestyles.mixin.compat.irons_spellbooks;

import dev.bsmp.bouncestyles.api.data.StyleData;
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Player.class, priority = 2000)
@MixinEnvironment
public abstract class SkinLayerFixMixin {

    @Inject(method = "irons_spellbooks$hideJacketLayers", at = @At("HEAD"), cancellable = true)
    private void bounceStyles$hideArmorCompat(PlayerModelPart part, CallbackInfoReturnable<Boolean> cir) {
        EquipmentSlot slot = switch (part) {
            case HAT -> EquipmentSlot.HEAD;

            case CAPE -> EquipmentSlot.BODY;
            case JACKET -> EquipmentSlot.BODY;
            case LEFT_SLEEVE -> EquipmentSlot.BODY;
            case RIGHT_SLEEVE -> EquipmentSlot.BODY;

            case LEFT_PANTS_LEG -> EquipmentSlot.LEGS;
            case RIGHT_PANTS_LEG -> EquipmentSlot.LEGS;
        };

        StyleData styleData = StyleData.getEntityData((Player) (Object) this);
        if (!styleData.isEquipmentSlotVisible(slot)) cir.cancel();
    }

}
