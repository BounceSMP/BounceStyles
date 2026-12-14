//~ avatar
package dev.bsmp.bouncestyles.mixin.common;

import dev.bsmp.bouncestyles.core.BounceStyles;
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
@MixinEnvironment
public abstract class EntityMixin {

    @Inject(method = "startSeenByPlayer", at = @At("HEAD"))
    void syncStyle(ServerPlayer player, CallbackInfo ci) {
        //~ if >= 1.21.5 'Player' -> 'Avatar'
        if(((Object) this) instanceof Avatar seen) {
            BounceStyles.startTrackingEntity(player, seen);
        }
    }

}
