//? if fabric {
//~ avatar
package dev.bsmp.bouncestyles.mixin.compat.flashback;

import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.flashback.record.Recorder;
import dev.bsmp.bouncestyles.api.data.StyleData;
import dev.bsmp.bouncestyles.compat.fabric.flashback.FlashbackCompat;
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Recorder.class)
@MixinEnvironment(type = MixinEnvironment.Env.CLIENT)
public abstract class RecorderMixin {

    @Inject(method = "writeSnapshot", at = @At("TAIL"))
    private void bounceStyles$writeStyleActions(boolean asActualSnapshot, CallbackInfo ci, @Local(name = "level") ClientLevel level) {
        level.entitiesForRendering().forEach(entity -> {
            if (entity instanceof Avatar avatar) {
                FlashbackCompat.recordStyleUpdate(avatar, StyleData.getEntityData(avatar));
            }
        });
    }

}
//? }